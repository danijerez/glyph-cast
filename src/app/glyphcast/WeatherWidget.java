package app.glyphcast;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// The weather on the home screen, drawn in dots like the matrix, without the LEDs that are off.
public class WeatherWidget extends AppWidgetProvider {
  // the options of a widget are the indexes chosen in the R.array.widget_* lists, percentages and colors, saved as widget_<option>_<widget id>
  private static final String[] OPTIONS = {"content", "frame", "shape", "date", "events", "transparency", "steps", "margin", "glow", "back", "shadow", "tint",
      "tint_weather", "tint_date", "tint_events", "tint_steps", "tint_text", "tint_museum", "tint_range", "range"};
  static final int AUTO = -1; // a color that follows another one
  private static final int[] DEFAULTS = {0, 0, 0, 0, 0, 0, 0, 0, 60, AUTO, AUTO, 0xFFFFFF, AUTO, AUTO, AUTO, AUTO, AUTO, AUTO, AUTO, 0};
  private static final String TEXT = "text";
  private static final String MUSEUM = "museum";
  private static final String TAP = "tap";
  private static final String ORDER = "order";
  private static final String FIRST_ORDER = "01234"; // the blocks below, from top to bottom
  static final int WEATHER_BLOCK = 0;
  static final int DATE_BLOCK = 1; // with the holidays
  static final int STEPS_BLOCK = 2;
  static final int MUSEUM_BLOCK = 3;
  static final int TEXT_BLOCK = 4;
  static final int BLOCKS = 5;
  static final String TAP_GLYPHCAST = "";
  static final String TAP_NOTHING = "-"; // anything else is the package of the app to open
  static final int CONTENT = 0;
  static final int FRAME = 1;
  static final int SHAPE = 2;
  static final int DATE = 3;
  static final int EVENTS = 4; // 0 shows them
  static final int TRANSPARENCY = 5; // of the background, 0 to 100 %
  static final int STEPS = 6; // 1 shows them
  static final int MARGIN = 7; // 0 fills the widget, 100 leaves half of it
  static final int GLOW = 8; // strength of the shadow
  static final int BACK = 9; // colors from here on
  static final int SHADOW = 10;
  static final int TINT = 11;
  static final int PARTS = 12; // one per part in Face
  static final int RANGE = PARTS + Face.PARTS; // 1 shows the high and the low
  private static final int DATE_NUMBERS = 1; // 0 hides it; 2 names the month
  private static final int DATE_WEEKDAY = 3;
  private static final int DATE_FULL = 4;
  private static final int FRAME_SQUARE = 0;
  private static final int SHAPE_ROUND = 0;
  private static final int[] OLD_COLORS = {0xFFFFFF, 0x000000, 0xFF2D36}; // up to 2.7.0: an index in "color", the next one was the color in "custom"
  private static final int OLD_CUSTOM = 0xFFB000;
  private static final float DARK = 0.18f; // darker dots go on a white background
  private static final int JOB = 1;
  private static final int STEPS_REFRESH = 5 * 60 * 1000;
  private static final float MAX_RATIO = 5; // bounds the size of the bitmap
  private static final int PIXELS = 400; // short side
  private static final int PICTURE_SIZE = Face.PICTURE * Face.SHRINK;
  private static final float CORNER = 0.18f; // of the short side
  private static final float ROW_RATIO = 1.2f;
  private static final float ROW_WORTH = 0.6f; // how small the dots may get to switch to a row
  private static final int OFF = 34; // as in MatrixView
  private static final float WIDEST_MARGIN = 0.25f; // of the short side

  // what one widget shows
  static final class Look {
    final int[] options;
    String text;
    final List<Museum> museum;
    String tap;
    String order;

    Look(int[] options, String text, List<Museum> museum, String tap, String order) {
      this.options = options;
      this.text = text;
      this.museum = museum;
      this.tap = tap;
      this.order = order;
    }
  }

  private record Layout(Face.Grid grid, float cell) {}

  @Override
  public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
    update(context);
    if (!stepped(context, ids(context))) return;
    PendingResult pending = goAsync();
    new Thread(() -> {
      refreshSteps(context);
      pending.finish();
    }).start();
  }

  // not on the main thread
  static void refreshSteps(Context context) {
    Steps.refresh(context);
    draw(context);
  }

  private static boolean stepped(Context context, int[] ids) {
    for (int id : ids) if (steps(context, options(context, id))) return true;
    return false;
  }

  private static boolean steps(Context context, int[] options) {
    return options[STEPS] > 0 && Steps.allowed(context, Steps.PERMISSIONS[0]);
  }

  private static int[] ids(Context context) {
    AppWidgetManager manager = context.getSystemService(AppWidgetManager.class);
    return manager == null ? new int[0] : manager.getAppWidgetIds(new ComponentName(context, WeatherWidget.class));
  }

  @Override
  public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle size) {
    draw(context); // resized
  }

  // width / height on a portrait screen
  static float ratio(Context context, int id) {
    Bundle size = context.getSystemService(AppWidgetManager.class).getAppWidgetOptions(id);
    int width = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
    int height = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
    return width > 0 && height > 0 ? Math.max(1 / MAX_RATIO, Math.min(MAX_RATIO, width / (float) height)) : 1;
  }

  @Override
  public void onDeleted(Context context, int[] ids) {
    SharedPreferences.Editor prefs = Weather.prefs(context).edit();
    for (int id : ids) {
      for (String option : OPTIONS) prefs.remove(key(option, id));
      for (String option : new String[] {TEXT, MUSEUM, TAP, ORDER, "color", "custom"}) prefs.remove(key(option, id));
    }
    prefs.apply();
  }

  private static String key(String option, int id) {
    return "widget_" + option + "_" + id;
  }

  static int[] options(Context context, int id) {
    int[] options = new int[OPTIONS.length];
    SharedPreferences prefs = Weather.prefs(context);
    for (int i = 0; i < options.length; i++) options[i] = prefs.getInt(key(OPTIONS[i], id), DEFAULTS[i]);
    if (!prefs.contains(key(OPTIONS[TINT], id))) {
      int old = prefs.getInt(key("color", id), 0);
      options[TINT] = old < OLD_COLORS.length ? OLD_COLORS[old] : prefs.getInt(key("custom", id), OLD_CUSTOM);
    }
    if (options[CONTENT] == Face.WIDGET_RANGE) { // up to 2.7.0 it was one more weather content
      options[CONTENT] = 0;
      options[RANGE] = 1;
    }
    return options;
  }

  static Look look(Context context, int id) {
    SharedPreferences prefs = Weather.prefs(context);
    return new Look(options(context, id), prefs.getString(key(TEXT, id), ""), Museum.list(prefs.getString(key(MUSEUM, id), "[]")), prefs.getString(key(TAP, id), TAP_GLYPHCAST),
        prefs.getString(key(ORDER, id), FIRST_ORDER));
  }

  static void save(Context context, int id, Look look) {
    SharedPreferences.Editor prefs = Weather.prefs(context).edit();
    for (int i = 0; i < OPTIONS.length; i++) prefs.putInt(key(OPTIONS[i], id), look.options[i]);
    prefs.putString(key(TEXT, id), look.text).putString(key(MUSEUM, id), Museum.json(look.museum))
        .putString(key(TAP, id), look.tap).putString(key(ORDER, id), look.order).apply();
  }

  // the Glyph Museum designs in all the widgets, once each, to credit their authors
  static Collection<Museum> museum(Context context) {
    Map<Integer, Museum> designs = new LinkedHashMap<>();
    for (int id : ids(context)) for (Museum design : look(context, id).museum) designs.put(design.id(), design);
    return designs.values();
  }

  // the color chosen, or the one it follows
  static int color(int[] options, int index) {
    if (options[index] != AUTO) return options[index];
    if (index == SHADOW) return color(options, BACK);
    if (index == BACK) return Color.luminance(options[TINT]) < DARK ? 0xFFFFFF : 0x000000;
    return options[TINT];
  }

  // draws what is known and downloads the weather if it is old
  static void update(Context context) {
    draw(context);
    boolean weather = false;
    for (int id : ids(context)) weather |= weather(options(context, id));
    if (!weather || !Weather.stale(context, Weather.WIDGET_SLACK)) return;
    // a receiver has 10 seconds, too few for a slow network: download in a job
    JobScheduler jobs = context.getSystemService(JobScheduler.class);
    if (jobs.getPendingJob(JOB) == null) jobs.schedule(new JobInfo.Builder(JOB, new ComponentName(context, WidgetJob.class)).setMinimumLatency(0).build());
  }

  static void draw(Context context) {
    AppWidgetManager manager = context.getSystemService(AppWidgetManager.class);
    int[] ids = ids(context);
    boolean dated = false;
    for (int id : ids) {
      Look look = look(context, id);
      int[] options = look.options;
      dated |= options[DATE] > 0 || options[EVENTS] == 0;
      RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget);
      Bitmap[] layers = bitmaps(context, look, ratio(context, id));
      views.setImageViewBitmap(R.id.background, layers[0]);
      views.setImageViewBitmap(R.id.dots, layers[1]);
      views.setContentDescription(R.id.matrix, (weather(options) ? Weather.describe(context) : context.getString(R.string.app_name)) + (options[DATE] > 0 ? ", " + date(context, options[DATE]) : "")
          + (steps(context, options) ? ", " + context.getString(R.string.widget_steps) + " " + Steps.today(context) : "") + (look.text.isBlank() ? "" : ", " + look.text));
      views.setOnClickPendingIntent(R.id.matrix, tap(context, look.tap));
      manager.updateAppWidget(id, views);
    }
    boolean stepped = stepped(context, ids);
    if (dated || stepped) redrawLater(context, ids, stepped);
  }

  // soon after midnight, or in some minutes to count the steps; it does not wake the phone, but waits until it wakes up
  private static void redrawLater(Context context, int[] ids, boolean stepped) {
    Calendar midnight = Calendar.getInstance();
    midnight.add(Calendar.DATE, 1);
    midnight.set(Calendar.HOUR_OF_DAY, 0);
    midnight.set(Calendar.MINUTE, 0);
    midnight.set(Calendar.SECOND, 1);
    long next = midnight.getTimeInMillis();
    if (stepped) next = Math.min(next, System.currentTimeMillis() + STEPS_REFRESH);
    Intent update = new Intent(context, WeatherWidget.class).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
    context.getSystemService(AlarmManager.class).set(AlarmManager.RTC, next,
        PendingIntent.getBroadcast(context, 0, update, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
  }

  // null when a tap does nothing
  private static PendingIntent tap(Context context, String tap) {
    if (tap.equals(TAP_NOTHING)) return null;
    Intent app = tap.equals(TAP_GLYPHCAST) ? null : context.getPackageManager().getLaunchIntentForPackage(tap);
    if (app == null) app = new Intent(context, MainActivity.class); // also when the app was removed
    return PendingIntent.getActivity(context, 0, app, PendingIntent.FLAG_IMMUTABLE);
  }

  private static String date(Context context, int style) {
    Calendar now = Calendar.getInstance();
    String day = Integer.toString(now.get(Calendar.DAY_OF_MONTH));
    String weekday = context.getResources().getStringArray(R.array.weekdays)[now.get(Calendar.DAY_OF_WEEK) - 1];
    if (style == DATE_WEEKDAY) return weekday + " " + day;
    int month = now.get(Calendar.MONTH);
    boolean numbers = style == DATE_NUMBERS;
    String name = numbers ? Integer.toString(month + 1) : context.getResources().getStringArray(R.array.months)[month];
    String separator = numbers ? "/" : " ";
    String order = new String(DateFormat.getDateFormatOrder(context));
    String date = order.indexOf('d') < order.indexOf('M') ? day + separator + name : name + separator + day;
    return style == DATE_FULL ? weekday + " " + date : date;
  }

  private static boolean weather(int[] options) {
    return options[CONTENT] != Face.WIDGET_NONE || options[RANGE] > 0;
  }

  static boolean shows(Look look, int block) {
    int[] options = look.options;
    return switch (block) {
      case WEATHER_BLOCK -> weather(options);
      case DATE_BLOCK -> options[DATE] > 0 || options[EVENTS] == 0;
      case STEPS_BLOCK -> options[STEPS] > 0;
      case MUSEUM_BLOCK -> !look.museum.isEmpty();
      default -> !look.text.isBlank();
    };
  }

  // whether there is anything to show, at least on holidays
  static boolean useful(Look look) {
    for (int block = 0; block < BLOCKS; block++) if (shows(look, block)) return true;
    return false;
  }

  // all but the designs, whose columns depend on the room
  private static Face.Grid[] blocks(Context context, Look look, boolean row) {
    int[] options = look.options;
    Face.Grid[] blocks = new Face.Grid[BLOCKS];
    Arrays.fill(blocks, Face.EMPTY);
    if (weather(options)) blocks[WEATHER_BLOCK] = Weather.widget(context, options[CONTENT], options[RANGE] > 0, row);
    blocks[DATE_BLOCK] = Face.caption(Face.EMPTY, options[EVENTS] == 0 ? Face.event(LocalDate.now()) : -1, options[DATE] > 0 ? date(context, options[DATE]) : "");
    if (steps(context, options)) blocks[STEPS_BLOCK] = Face.steps(Face.EMPTY, Steps.today(context), Steps.walking(context));
    blocks[TEXT_BLOCK] = Face.text(look.text, WeatherWidget::picture);
    return blocks;
  }

  // An emoji in its colors, or a character of another alphabet: drawn big, each dot takes the average of its square.
  private static Face.Grid picture(String character) {
    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    paint.setColor(Color.WHITE);
    paint.setTextSize(PICTURE_SIZE);
    if (character.isBlank() || !paint.hasGlyph(character)) return null;
    Rect bounds = new Rect();
    paint.getTextBounds(character, 0, character.length(), bounds);
    if (bounds.isEmpty()) return null;
    Bitmap bitmap = Bitmap.createBitmap(PICTURE_SIZE, PICTURE_SIZE, Bitmap.Config.ARGB_8888);
    Canvas canvas = new Canvas(bitmap);
    float scale = PICTURE_SIZE / (float) Math.max(bounds.width(), bounds.height());
    canvas.translate(PICTURE_SIZE / 2f, PICTURE_SIZE / 2f);
    canvas.scale(scale, scale);
    canvas.drawText(character, -bounds.exactCenterX(), -bounds.exactCenterY(), paint);
    int[] big = new int[PICTURE_SIZE * PICTURE_SIZE];
    bitmap.getPixels(big, 0, PICTURE_SIZE, 0, 0, PICTURE_SIZE, PICTURE_SIZE);
    return Face.shrink(big);
  }

  // the designs go in as many columns as make everything biggest
  private static Layout layout(Face.Grid[] blocks, Look look, float width, float height, float corner, float limit) {
    List<int[]> designs = look.museum.stream().map(Museum::leds).toList();
    Layout best = null;
    for (int columns = Math.max(1, designs.size()); columns > 0; columns--) {
      if (!designs.isEmpty()) blocks[MUSEUM_BLOCK] = Face.designs(designs, columns);
      Face.Grid all = Face.EMPTY;
      for (char block : look.order.toCharArray()) all = Face.under(all, blocks[block - '0']);
      float cell = Face.fit(all, width, height, corner, limit);
      if (best == null || cell > best.cell()) best = new Layout(all, cell);
    }
    return best;
  }

  // The background and the dots. Launchers may report a size a bit smaller than the real one: the background stretches to fill it, the dots do not.
  static Bitmap[] bitmaps(Context context, Look look, float ratio) {
    int[] options = look.options;
    int width = Math.round(PIXELS * Math.max(1, ratio)); // the background fills the widget: a rectangle, or a pill when round
    int height = Math.round(PIXELS * Math.max(1, 1 / ratio));
    float margin = PIXELS * WIDEST_MARGIN * options[MARGIN] / 100;
    float innerWidth = width - 2 * margin;
    float innerHeight = height - 2 * margin;
    float side = PIXELS - 2 * margin;
    float corner = side * (options[FRAME] == FRAME_SQUARE ? CORNER : 0.5f);
    Layout layout = layout(blocks(context, look, false), look, innerWidth, innerHeight, corner, side / Face.WIDGET_SPANS[options[CONTENT] == 0 && options[RANGE] > 0 ? Face.WIDGET_RANGE : options[CONTENT]]);
    Bitmap background = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    Bitmap front = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    if (layout.grid().empty()) {
      if (options[STEPS] == 0) return new Bitmap[] {background, front}; // only holidays, and today is not one
      layout = new Layout(new Face.Grid(Face.unknown(), Face.SIZE), layout.cell()); // the permission was removed
    }
    if (ratio > ROW_RATIO && options[CONTENT] == 0 && Weather.fresh(context)) { // side by side, unless it gets tiny
      Layout row = layout(blocks(context, look, true), look, innerWidth, innerHeight, corner, innerHeight / Face.ROW_SPAN);
      if (row.cell() > layout.cell() * ROW_WORTH) layout = row;
    }
    Canvas canvas = new Canvas(front);
    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    int back = color(options, BACK);
    int shadow = color(options, SHADOW);
    paint.setColor(255 * (100 - options[TRANSPARENCY]) / 100 << 24 | back);
    new Canvas(background).drawRoundRect(margin, margin, width - margin, height - margin, corner, corner, paint);
    boolean square = options[SHAPE] != SHAPE_ROUND;
    if (options[GLOW] > 0 && (options[TRANSPARENCY] > 0 || shadow != back)) { // it keeps the dots readable on any wallpaper
      Bitmap solid = Bitmap.createBitmap(width, height, Bitmap.Config.ALPHA_8);
      dots(new Canvas(solid), layout, square, null);
      Paint blur = new Paint();
      blur.setMaskFilter(new BlurMaskFilter(layout.cell() * 0.5f * options[GLOW] / 100, BlurMaskFilter.Blur.NORMAL));
      int[] offset = new int[2];
      Bitmap blurred = solid.extractAlpha(blur, offset);
      paint.setColor(255 * options[GLOW] / 100 << 24 | shadow);
      canvas.drawBitmap(blurred, offset[0], offset[1], paint);
    }
    int[] colors = new int[Face.PARTS];
    for (int i = 0; i < colors.length; i++) colors[i] = color(options, PARTS + i);
    dots(canvas, layout, square, colors);
    return new Bitmap[] {background, front};
  }

  // colors: one for each part, or null to draw the dots solid
  private static void dots(Canvas canvas, Layout layout, boolean square, int[] colors) {
    int[] pixels = layout.grid().pixels();
    int columns = layout.grid().columns();
    float cell = layout.cell();
    float reach = cell * 0.38f;
    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    for (int i = 0; i < pixels.length; i++) {
      if (pixels[i] == 0) continue;
      if (colors != null && pixels[i] >= Face.COLORED) paint.setColor(0xFF000000 | pixels[i]);
      else if (colors != null) paint.setColor((OFF + (pixels[i] & 255) * (255 - OFF) / 255) << 24 | colors[pixels[i] >> 8]);
      float x = canvas.getWidth() / 2f + (i % columns - (columns - 1) / 2f) * cell;
      float y = canvas.getHeight() / 2f + (i / columns - (layout.grid().rows() - 1) / 2f) * cell;
      if (square) canvas.drawRect(x - reach, y - reach, x + reach, y + reach, paint);
      else canvas.drawCircle(x, y, reach, paint);
    }
  }
}
