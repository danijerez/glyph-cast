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
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.util.Calendar;

// The weather on the home screen, drawn in dots like the matrix, without the LEDs that are off.
public class WeatherWidget extends AppWidgetProvider {
  // the options of a widget are the indexes chosen in the R.array.widget_* lists, the transparency and the custom color, saved as widget_<option>_<widget id>
  private static final String[] OPTIONS = {"content", "frame", "shape", "color", "date", "events", "transparency", "custom", "steps"};
  private static final int[] DEFAULTS = {0, 0, 0, 0, 0, 0, 0, 0xFFB000, 0};
  static final int CONTENT = 0;
  static final int FRAME = 1;
  static final int SHAPE = 2;
  static final int COLOR = 3;
  static final int DATE = 4;
  static final int EVENTS = 5; // 0 shows them
  static final int TRANSPARENCY = 6; // of the background, 0 to 100 %
  static final int CUSTOM = 7;
  static final int STEPS = 8; // 1 shows them
  private static final int DATE_NUMBERS = 1; // 0 hides it; 2 names the month
  private static final int DATE_WEEKDAY = 3;
  private static final int DATE_FULL = 4;
  private static final int FRAME_SQUARE = 0;
  private static final int SHAPE_ROUND = 0;
  static final int[] COLORS = {0xFFFFFF, 0x000000, 0xFF2D36}; // the next one in the list is the custom color
  private static final float DARK = 0.18f; // darker dots go on a white background
  private static final int JOB = 1;
  private static final int STEPS_REFRESH = 5 * 60 * 1000;
  private static final float MAX_RATIO = 5; // bounds the size of the bitmap
  private static final int PIXELS = 400; // short side
  private static final float CORNER = 0.18f; // of the short side
  private static final float ROW_RATIO = 1.2f;
  private static final float ROW_WORTH = 0.6f; // how small the dots may get to switch to a row
  private static final int OFF = 34; // as in MatrixView
  private static final int SHADOW = 0x99;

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
    for (int id : ids) for (String option : OPTIONS) prefs.remove(key(option, id));
    prefs.apply();
  }

  private static String key(String option, int id) {
    return "widget_" + option + "_" + id;
  }

  static int[] options(Context context, int id) {
    int[] options = new int[OPTIONS.length];
    for (int i = 0; i < options.length; i++) options[i] = Weather.prefs(context).getInt(key(OPTIONS[i], id), DEFAULTS[i]);
    return options;
  }

  static void save(Context context, int id, int[] options) {
    SharedPreferences.Editor prefs = Weather.prefs(context).edit();
    for (int i = 0; i < options.length; i++) prefs.putInt(key(OPTIONS[i], id), options[i]);
    prefs.apply();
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
      int[] options = options(context, id);
      dated |= options[DATE] > 0 || options[EVENTS] == 0;
      RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget);
      views.setImageViewBitmap(R.id.matrix, bitmap(context, options, ratio(context, id)));
      views.setContentDescription(R.id.matrix, (weather(options) ? Weather.describe(context) : context.getString(R.string.app_name)) + (options[DATE] > 0 ? ", " + date(context, options[DATE]) : "")
          + (steps(context, options) ? ", " + context.getString(R.string.widget_steps) + " " + Steps.today(context) : ""));
      views.setOnClickPendingIntent(R.id.matrix, PendingIntent.getActivity(context, 0,
          new Intent(context, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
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
    return options[CONTENT] != Face.WIDGET_NONE;
  }

  // whether there is anything to show, at least on holidays
  static boolean useful(int[] options) {
    return weather(options) || options[DATE] > 0 || options[EVENTS] == 0 || options[STEPS] > 0;
  }

  private static Face.Grid grid(Context context, int[] options, boolean row) {
    int[] pixels = weather(options) ? Weather.widget(context, options[CONTENT], row) : new int[Face.SIZE * Face.SIZE];
    int event = options[EVENTS] == 0 ? Face.event(LocalDate.now()) : -1;
    String date = options[DATE] > 0 ? date(context, options[DATE]) : "";
    Face.Grid grid = event >= 0 || !date.isEmpty() ? Face.caption(pixels, event, date) : new Face.Grid(pixels, pixels.length / Face.SIZE);
    if (steps(context, options)) return Face.steps(grid, Steps.today(context), Steps.walking(context));
    return grid.empty() && options[STEPS] > 0 ? new Face.Grid(Face.unknown(), Face.SIZE) : grid; // the permission was removed
  }

  static Bitmap bitmap(Context context, int[] options, float ratio) {
    Face.Grid grid = grid(context, options, false);
    int width = Math.round(PIXELS * Math.max(1, ratio)); // the background fills the widget: a rectangle, or a pill when round
    int height = Math.round(PIXELS * Math.max(1, 1 / ratio));
    if (grid.empty()) return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888); // only holidays, and today is not one
    float corner = PIXELS * (options[FRAME] == FRAME_SQUARE ? CORNER : 0.5f);
    float cell = Face.fit(grid, width, height, corner, PIXELS / (float) Face.WIDGET_SPANS[options[CONTENT]]);
    if (ratio > ROW_RATIO && options[CONTENT] <= Face.WIDGET_RANGE && Weather.fresh(context)) { // side by side, unless it gets tiny
      Face.Grid row = grid(context, options, true);
      float rowCell = Face.fit(row, width, height, corner, height / (float) Face.ROW_SPAN);
      if (rowCell > cell * ROW_WORTH) {
        grid = row;
        cell = rowCell;
      }
    }
    int[] pixels = grid.pixels();
    int columns = grid.columns();
    int color = options[COLOR] < COLORS.length ? COLORS[options[COLOR]] : options[CUSTOM];
    int back = Color.luminance(color) < DARK ? 0xFFFFFF : 0x000000;
    Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    Canvas canvas = new Canvas(bitmap);
    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    int transparency = options[TRANSPARENCY];
    paint.setColor(255 * (100 - transparency) / 100 << 24 | back);
    canvas.drawRoundRect(0, 0, width, height, corner, corner, paint);
    // the more transparent, the stronger the shadow that keeps the dots readable on any wallpaper
    if (transparency > 0) paint.setShadowLayer(cell * 0.3f, 0, 0, SHADOW * transparency / 100 << 24 | back);
    float reach = cell * 0.38f;
    for (int i = 0; i < pixels.length; i++) {
      if (pixels[i] == 0) continue;
      paint.setColor((OFF + pixels[i] * (255 - OFF) / 255) << 24 | color);
      float x = width / 2f + (i % columns - (columns - 1) / 2f) * cell;
      float y = height / 2f + (i / columns - (grid.rows() - 1) / 2f) * cell;
      if (options[SHAPE] == SHAPE_ROUND) canvas.drawCircle(x, y, reach, paint);
      else canvas.drawRect(x - reach, y - reach, x + reach, y + reach, paint);
    }
    return bitmap;
  }
}
