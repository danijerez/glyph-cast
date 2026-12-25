package app.glyphcast;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.BatteryManager;
import android.os.PowerManager;
import android.text.format.DateFormat;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import org.json.JSONArray;
import org.json.JSONObject;

final class Weather {
  static final int[] REFRESH_MINUTES = {15, 30, 60};
  static final int REFRESH_DEFAULT = 1; // 30 minutes
  private static final long RETRY = 5 * 60 * 1000L;
  // the widget wakes up every 30 minutes: without slack it would find 29-minute-old weather and skip every other update
  static final long WIDGET_SLACK = 5 * 60 * 1000L;
  private static final long EXPIRE = 3 * 60 * 60 * 1000L;
  private static final int TIMEOUT = 10000;
  static final String FAHRENHEIT = "fahrenheit";
  static final String CLOCK = "clock";
  static final String SHOW_TIME = "show_time";
  static final String SHOW_WEATHER = "show_weather";
  static final String SHOW_BATTERY = "show_battery";
  static final String BRIGHTNESS = "brightness";
  static final String SHOW_RAIN = "show_rain";
  static final String SHOW_TEMPERATURE = "show_temperature";
  static final String REFRESH_EVERY = "refresh_every";
  static final String BATTERY_STYLE = "battery_style";
  static final String NIGHT = "night";
  static final String LAYOUT = "layout";
  static final String POCKET = "pocket";
  static final String ANIMATE = "animate";
  static final String NIGHT_FROM = "night_from";
  static final String NIGHT_TO = "night_to";
  static final String SAMPLE = "sample";
  static final String SAMPLE_UNTIL = "sample_until";
  static final long SAMPLE_TIME = 5000;
  static final int CLOCK_AUTO = 0;
  static final int CLOCK_24 = 1;
  static final int CLOCK_12 = 2;
  static final int FULL_BRIGHTNESS = 100;
  static final int NIGHT_START = 23 * 60;
  static final int NIGHT_END = 7 * 60;
  private static final int NIGHT_BRIGHTNESS = 35;
  // ponytail: guessed lowest level the LEDs still show; calibrate on the phone
  private static final int MIN_LEVEL = 16;
  private static final int RESULTS = 5;
  private static final double RAIN_THRESHOLD = 0.1;

  private Weather() {}

  // next: milliseconds until the picture changes on its own, 0 when it stays still
  record Frame(int[] pixels, long next) {}

  record Place(String name, String detail, double latitude, double longitude) {}

  static SharedPreferences prefs(Context context) {
    return context.getSharedPreferences("weather", Context.MODE_PRIVATE);
  }

  static List<Place> places(String name) throws Exception {
    JSONArray results = get("https://geocoding-api.open-meteo.com/v1/search?count=" + RESULTS + "&language="
        + Locale.getDefault().getLanguage() + "&name=" + URLEncoder.encode(name, "UTF-8")).optJSONArray("results");
    List<Place> places = new ArrayList<>();
    for (int i = 0; results != null && i < results.length(); i++) {
      JSONObject result = results.getJSONObject(i);
      String city = result.getString("name");
      String country = result.optString("country");
      places.add(new Place(label(city, country), label(city, result.optString("admin1"), country),
          result.getDouble("latitude"), result.getDouble("longitude")));
    }
    return places;
  }

  // synchronized with refresh, so a request still running for the old city cannot overwrite the new one
  static synchronized boolean choose(Context context, Place place) {
    prefs(context).edit()
        .putFloat("lat", (float) place.latitude())
        .putFloat("lon", (float) place.longitude())
        .putString("place", place.name())
        .remove("updated")
        .commit();
    return refresh(context);
  }

  private static String label(String... parts) {
    StringJoiner label = new StringJoiner(", ");
    for (String part : parts) if (!part.isEmpty()) label.add(part);
    return label.toString();
  }

  static boolean stale(Context context) {
    return stale(context, 0);
  }

  static boolean stale(Context context, long slack) {
    SharedPreferences prefs = prefs(context);
    long now = System.currentTimeMillis();
    return prefs.contains("lat") && now - prefs.getLong("tried", 0) > RETRY
        && (!prefs.contains("max") || now - prefs.getLong("updated", 0) > REFRESH_MINUTES[prefs.getInt(REFRESH_EVERY, REFRESH_DEFAULT)] * 60000L - slack);
  }

  static synchronized boolean refresh(Context context) {
    SharedPreferences prefs = prefs(context);
    if (!prefs.contains("lat")) return false;
    try {
      JSONObject forecast = get("https://api.open-meteo.com/v1/forecast?current=temperature_2m,weather_code,is_day"
          + "&minutely_15=precipitation&forecast_minutely_15=4&daily=temperature_2m_max,temperature_2m_min&forecast_days=1&timezone=auto"
          + "&latitude=" + prefs.getFloat("lat", 0) + "&longitude=" + prefs.getFloat("lon", 0));
      JSONObject current = forecast.getJSONObject("current");
      JSONArray rain = forecast.getJSONObject("minutely_15").getJSONArray("precipitation");
      boolean rainSoon = false;
      for (int i = 0; i < rain.length(); i++) rainSoon |= rain.optDouble(i, 0) >= RAIN_THRESHOLD;
      JSONObject daily = forecast.getJSONObject("daily");
      prefs.edit()
          .putBoolean("rain_soon", rainSoon)
          .putFloat("max", (float) daily.getJSONArray("temperature_2m_max").getDouble(0))
          .putFloat("min", (float) daily.getJSONArray("temperature_2m_min").getDouble(0))
          .putFloat("celsius", (float) current.getDouble("temperature_2m"))
          .putInt("code", current.getInt("weather_code"))
          .putBoolean("day", current.getInt("is_day") == 1)
          .putLong("updated", System.currentTimeMillis())
          .commit();
      WeatherWidget.draw(context);
      return true;
    } catch (Exception offline) {
      prefs.edit().putLong("tried", System.currentTimeMillis()).apply();
      return false;
    }
  }

  static boolean fresh(Context context) {
    SharedPreferences prefs = prefs(context);
    return prefs.contains("max") && System.currentTimeMillis() - prefs.getLong("updated", 0) < EXPIRE;
  }

  static Face.Scene scene(Context context) {
    SharedPreferences prefs = prefs(context);
    Calendar now = Calendar.getInstance();
    int hour = now.get(Calendar.HOUR_OF_DAY);
    int clock = prefs.getInt(CLOCK, CLOCK_AUTO);
    boolean twelve = clock == CLOCK_12 || (clock == CLOCK_AUTO && !DateFormat.is24HourFormat(context));
    if (twelve) hour = hour % 12 == 0 ? 12 : hour % 12;
    boolean weather = fresh(context) && prefs.getBoolean(SHOW_WEATHER, true);
    boolean day = prefs.getBoolean("day", true);
    int eclipse = Face.eclipse(now.getTimeInMillis(), day);
    double moon = Face.moonPhase(now.getTimeInMillis());
    if (prefs.getFloat("lat", 0) < 0) moon = 1 - moon; // the southern hemisphere sees the moon mirrored
    boolean charging = context.getSystemService(BatteryManager.class).isCharging();
    boolean still = !charging && !context.getSystemService(PowerManager.class).isInteractive(); // tick 0: nothing moves
    return new Face.Scene(hour, now.get(Calendar.MINUTE), weather ? degrees(prefs, "celsius") : null,
        eclipse >= 0 ? eclipse : Face.kind(prefs.getInt("code", 0)), day, moon,
        battery(context), charging, weather && prefs.getBoolean(SHOW_RAIN, true) && prefs.getBoolean("rain_soon", false),
        still ? 0 : now.getTimeInMillis() / Face.FRAME, prefs.getInt(LAYOUT, Face.WEATHER_ON_TOP), twelve,
        !weather || prefs.getBoolean(SHOW_TIME, true),
        animates(context),
        prefs.getBoolean(SHOW_TEMPERATURE, true), batteryStyle(prefs));
  }

  // at full brightness: it is a screen, not the LEDs
  static Face.Grid widget(Context context, int content, boolean range, boolean row) {
    if (!fresh(context)) return new Face.Grid(Face.unknown(), Face.SIZE);
    SharedPreferences prefs = prefs(context);
    Face.Scene now = scene(context);
    int temperature = degrees(prefs, "celsius");
    int max = degrees(prefs, "max");
    int min = degrees(prefs, "min");
    if (content == Face.WIDGET_NONE) return Face.range(new int[Face.SIZE * Face.SIZE], max, min);
    boolean together = content == 0 && range; // drawn as one picture
    if (together) content = Face.WIDGET_RANGE;
    int[] pixels = row ? Face.widgetRow(content, now.kind(), now.day(), now.moon(), now.rainSoon(), temperature, max, min)
        : Face.widget(content, now.kind(), now.day(), now.moon(), now.rainSoon(), temperature, max, min);
    return range && !together ? Face.range(pixels, max, min) : new Face.Grid(pixels, pixels.length / Face.SIZE);
  }

  // the widget, for screen readers
  static String describe(Context context) {
    if (!fresh(context)) return context.getString(R.string.app_name);
    return context.getResources().getStringArray(R.array.icon_names)[scene(context).kind()] + ", " + degrees(prefs(context), "celsius") + "°";
  }

  // percentage, -1 when hidden
  private static int battery(Context context) {
    return prefs(context).getBoolean(SHOW_BATTERY, true)
        ? context.getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) : -1;
  }

  // versions up to 2.5.0 stored zigzag or dots as a boolean
  static int batteryStyle(SharedPreferences prefs) {
    return prefs.getInt(BATTERY_STYLE, prefs.getBoolean("battery_zigzag", true) ? Face.ZIGZAG : Face.DOTS);
  }

  static Frame frame(Context context) {
    long now = System.currentTimeMillis();
    long left = prefs(context).getLong(SAMPLE_UNTIL, 0) - now;
    if (left > 0) { // a gallery icon being shown
      int sample = prefs(context).getInt(SAMPLE, 0);
      boolean animate = animates(context);
      long next = animate && Face.sampleMoves(sample) ? Math.min(left, Face.FRAME - now % Face.FRAME) : left;
      return new Frame(dim(context, Face.sample(sample, animate ? now / Face.FRAME : -1)), next);
    }
    Face.Scene scene = scene(context);
    long interval = scene.tick() == 0 ? 0 : Face.interval(scene);
    return new Frame(dim(context, Face.draw(scene)), interval > 0 ? interval - now % interval : 0);
  }

  // the icon animation runs only while the screen is on, to save battery
  static boolean animates(Context context) {
    return prefs(context).getBoolean(ANIMATE, true) && context.getSystemService(PowerManager.class).isInteractive();
  }

  static int[] detail(Context context) {
    SharedPreferences prefs = prefs(context);
    return dim(context, Face.detail(degrees(prefs, "max"), degrees(prefs, "min"), battery(context)));
  }

  private static int degrees(SharedPreferences prefs, String key) {
    float celsius = prefs.getFloat(key, 0);
    return Math.round(prefs.getBoolean(FAHRENHEIT, false) ? celsius * 9 / 5 + 32 : celsius);
  }

  private static int[] dim(Context context, int[] pixels) {
    SharedPreferences prefs = prefs(context);
    Calendar now = Calendar.getInstance();
    int minute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
    int from = prefs.getInt(NIGHT_FROM, NIGHT_START);
    int to = prefs.getInt(NIGHT_TO, NIGHT_END);
    boolean night = prefs.getBoolean(NIGHT, true) && (from <= to ? minute >= from && minute < to : minute >= from || minute < to);
    int brightness = prefs.getInt(BRIGHTNESS, FULL_BRIGHTNESS) * (night ? NIGHT_BRIGHTNESS : FULL_BRIGHTNESS) / FULL_BRIGHTNESS;
    int top = 255 * brightness / FULL_BRIGHTNESS;
    for (int i = 0; i < pixels.length; i++) {
      if (pixels[i] > 0) pixels[i] = MIN_LEVEL + pixels[i] * (top - MIN_LEVEL) / 255;
    }
    return pixels;
  }

  static JSONObject get(String url) throws Exception {
    return new JSONObject(download(url));
  }

  static String download(String url) throws IOException {
    HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
    connection.setConnectTimeout(TIMEOUT);
    connection.setReadTimeout(TIMEOUT);
    try (InputStream in = connection.getInputStream()) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } finally {
      connection.disconnect();
    }
  }
}
