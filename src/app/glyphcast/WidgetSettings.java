package app.glyphcast;

import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;

// The options of one widget: opened when it is added, and from the edit button of its long press menu.
public class WidgetSettings extends Screen implements TextWatcher {
  private static final int WALLPAPER = 0xFF5F7390; // behind the preview, to tell the background apart
  private static final int PREVIEW = 200;
  private static final int[] SWATCHES = {0xFFFFFF, 0x000000, 0xFF2D36, 0xFFB000, 0x35D06A, 0x35C9F0, 0x4C7DFF, 0xFF6FB5};
  private static final int LONGEST_TEXT = 32;
  private static final int MOST_DESIGNS = 12;
  private static final int THUMBNAIL = 40;
  private static final int APPS = 360; // height of the list
  private static final int[] RAINBOW = {0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000};
  private WeatherWidget.Look look;
  private int[] options; // the ones in look
  private float ratio;
  private ImageView preview;
  private LinearLayout steps;
  private LinearLayout designs;
  private TextView add;
  private LinearLayout order;
  private String ordered = ""; // what the order card shows
  private final List<View> swatches = new ArrayList<>(); // tagged with their option
  private SeekBar hue;
  private SeekBar saturation;
  private SeekBar brightness;

  @Override
  protected void onCreate(Bundle state) {
    super.onCreate(state);
    int id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
    Intent result = new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
    setResult(RESULT_CANCELED, result); // going back while adding a widget leaves it out
    if (id == AppWidgetManager.INVALID_APPWIDGET_ID) {
      finish();
      return;
    }
    look = WeatherWidget.look(this, id);
    options = look.options;
    ratio = WeatherWidget.ratio(this, id);
    getWindow().setStatusBarColor(BACKGROUND);
    getWindow().setNavigationBarColor(BACKGROUND);

    LinearLayout page = new LinearLayout(this); // the preview and the button stay in place while the options scroll
    page.setOrientation(LinearLayout.VERTICAL);
    page.setBackgroundColor(BACKGROUND);
    page.setPadding(dp(GAP), dp(GAP), dp(GAP), dp(GAP));
    preview = new ImageView(this);
    preview.setBackground(round(WALLPAPER, RADIUS));
    preview.setPadding(dp(GAP), dp(GAP), dp(GAP), dp(GAP));
    page.addView(preview, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(PREVIEW)));

    LinearLayout list = new LinearLayout(this);
    list.setOrientation(LinearLayout.VERTICAL);
    LinearLayout content = card();
    content.addView(text(getString(R.string.widget_show), 13, MUTED, true));
    content.addView(colored(option(R.string.widget_content, R.array.widget_contents, WeatherWidget.CONTENT), R.string.widget_content, Face.WEATHER));
    content.addView(colored(option(R.string.widget_range, R.array.widget_steps, WeatherWidget.RANGE), R.string.widget_range, Face.RANGE));
    content.addView(colored(option(R.string.widget_date, R.array.widget_dates, WeatherWidget.DATE), R.string.widget_date, Face.DATE));
    content.addView(colored(option(R.string.widget_events, R.array.widget_events, WeatherWidget.EVENTS), R.string.widget_events, Face.EVENT));
    steps = option(R.string.widget_steps, R.array.widget_steps, WeatherWidget.STEPS);
    content.addView(colored(steps, R.string.widget_steps, Face.STEPS));
    content.addView(colored(line(R.string.widget_text), R.string.widget_text, Face.TEXT));
    EditText text = new EditText(this);
    text.setText(look.text);
    text.setHint(R.string.widget_text_hint);
    text.setSingleLine();
    text.setTextSize(15);
    text.setTextColor(TEXT);
    text.setHintTextColor(MUTED);
    text.setFilters(new InputFilter[] {new InputFilter.LengthFilter(LONGEST_TEXT)});
    text.setBackground(round(FIELD, CONTROL / 2));
    text.setPadding(dp(GAP), 0, dp(GAP), 0);
    text.addTextChangedListener(this);
    content.addView(text, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(CONTROL)));
    list.addView(content, margins(match(), GAP));

    LinearLayout museum = card();
    LinearLayout header = line(R.string.museum);
    add = chip(getString(R.string.museum_add));
    add.setOnClickListener(view -> askDesign());
    header.addView(add);
    museum.addView(colored(header, R.string.museum, Face.MUSEUM));
    designs = new LinearLayout(this);
    designs.setOrientation(LinearLayout.VERTICAL);
    museum.addView(designs);
    list.addView(museum, margins(match(), GAP));
    listDesigns();
    order = card();
    list.addView(order, margins(match(), GAP));
    LinearLayout background = card();
    LinearLayout frame = option(R.string.widget_background, R.array.widget_backgrounds, WeatherWidget.FRAME);
    frame.addView(swatch(R.string.widget_background, WeatherWidget.BACK), 1);
    background.addView(frame);
    percentage(background, R.string.widget_transparency, WeatherWidget.TRANSPARENCY);
    percentage(background, R.string.widget_margin, WeatherWidget.MARGIN);
    percentage(background, R.string.widget_shadow, WeatherWidget.GLOW).addView(swatch(R.string.widget_shadow, WeatherWidget.SHADOW), 1);
    list.addView(background, margins(match(), GAP));
    LinearLayout dots = card();
    dots.addView(option(R.string.widget_shape, R.array.widget_shapes, WeatherWidget.SHAPE));
    LinearLayout tint = line(R.string.widget_color);
    tint.addView(swatch(R.string.widget_color, WeatherWidget.TINT));
    dots.addView(tint);
    dots.addView(text(getString(R.string.widget_color_help), 13, MUTED, false));
    list.addView(dots, margins(match(), GAP));
    LinearLayout touch = card();
    LinearLayout tap = line(R.string.widget_tap);
    TextView app = chip(appName(look.tap));
    app.setMaxWidth(dp(PREVIEW));
    app.setSingleLine();
    app.setOnClickListener(view -> new Thread(() -> askApp(app)).start()); // reading the names of the apps takes a while
    tap.addView(app);
    touch.addView(tap);
    list.addView(touch, margins(match(), GAP));
    ScrollView scroll = new ScrollView(this);
    scroll.addView(list);
    page.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

    TextView save = text(getString(R.string.widget_save), 15, BACKGROUND, true);
    save.setGravity(Gravity.CENTER);
    save.setBackground(round(TEXT, CONTROL / 2));
    save.setOnClickListener(view -> {
      if (!WeatherWidget.useful(look)) {
        Toast.makeText(this, R.string.widget_empty, Toast.LENGTH_LONG).show();
        return;
      }
      WeatherWidget.save(this, id, look);
      WeatherWidget.update(this);
      if (options[WeatherWidget.STEPS] > 0) countSteps(getApplicationContext());
      setResult(RESULT_OK, result);
      finish();
    });
    page.addView(save, margins(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(CONTROL + 4)), GAP));
    setContentView(page);
    show();
  }

  // the name on the left, the chosen option on the right
  private LinearLayout option(int title, int names, int index) {
    LinearLayout line = line(title);
    boolean gap = index == WeatherWidget.CONTENT; // Face.WIDGET_RANGE is not in the list
    line.addView(picker(title, names, () -> gap && options[index] > 0 ? options[index] - 1 : options[index], picked -> {
      options[index] = gap && picked > 0 ? picked + 1 : picked;
      show();
      if (index == WeatherWidget.STEPS && picked > 0) requestPermissions(Steps.PERMISSIONS, 0);
    }));
    return line;
  }

  @Override
  public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
    if (!Steps.allowed(this, Steps.PERMISSIONS[0])) {
      options[WeatherWidget.STEPS] = 0;
      ((TextView) steps.getChildAt(steps.getChildCount() - 1)).setText(getResources().getStringArray(R.array.widget_steps)[0]);
      Toast.makeText(this, R.string.steps_denied, Toast.LENGTH_LONG).show();
    } else {
      if (!Steps.allowed(this, Steps.BACKGROUND)) Toast.makeText(this, R.string.steps_foreground, Toast.LENGTH_LONG).show();
      countSteps(this);
    }
    show();
  }

  private void countSteps(Context context) {
    new Thread(() -> {
      WeatherWidget.refreshSteps(context);
      runOnUiThread(this::show);
    }).start();
  }

  private String appName(String tap) {
    if (tap.equals(WeatherWidget.TAP_NOTHING)) return getString(R.string.widget_tap_nothing);
    try {
      if (!tap.equals(WeatherWidget.TAP_GLYPHCAST)) {
        return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(tap, 0)).toString();
      }
    } catch (PackageManager.NameNotFoundException removed) {
      look.tap = WeatherWidget.TAP_GLYPHCAST;
    }
    return getString(R.string.app_name);
  }

  // GlyphCast, nothing, and every other app by name
  private void askApp(TextView chip) {
    Map<String, String> names = new HashMap<>(); // by package
    for (ResolveInfo app : getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
      names.putIfAbsent(app.activityInfo.packageName, app.activityInfo.applicationInfo.loadLabel(getPackageManager()).toString());
    }
    names.remove(getPackageName());
    List<String> taps = new ArrayList<>(names.keySet());
    taps.sort(Comparator.comparing(names::get, Collator.getInstance()));
    taps.add(0, WeatherWidget.TAP_GLYPHCAST);
    taps.add(1, WeatherWidget.TAP_NOTHING);
    names.put(WeatherWidget.TAP_GLYPHCAST, getString(R.string.app_name));
    names.put(WeatherWidget.TAP_NOTHING, getString(R.string.widget_tap_nothing));
    List<App> apps = taps.stream().map(tap -> new App(tap, names.get(tap))).toList();
    runOnUiThread(() -> {
      if (!isFinishing() && !isDestroyed()) chooseApp(chip, apps);
    });
  }

  // the list shows its name, and the search looks at the start of each word in it
  private record App(String tap, String name) {
    @Override
    public String toString() {
      return name;
    }
  }

  private void chooseApp(TextView chip, List<App> apps) {
    ArrayAdapter<App> found = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, apps);
    EditText search = new EditText(this);
    search.setHint(R.string.search);
    search.setSingleLine();
    search.addTextChangedListener(new Search(found));
    ListView list = new ListView(this);
    list.setAdapter(found);
    LinearLayout box = new LinearLayout(this);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setPadding(dp(GAP), 0, dp(GAP), 0);
    box.addView(search, match());
    box.addView(list, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(APPS), 1)); // shrinks to make room for the keyboard
    AlertDialog dialog = new AlertDialog.Builder(this).setTitle(R.string.widget_tap).setView(box)
        .setNegativeButton(android.R.string.cancel, null).create();
    list.setOnItemClickListener((parent, view, position, id) -> {
      App app = found.getItem(position);
      look.tap = app.tap();
      chip.setText(app.name());
      dialog.dismiss();
    });
    dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    dialog.show();
  }

  private record Search(ArrayAdapter<App> apps) implements TextWatcher {
    @Override
    public void beforeTextChanged(CharSequence text, int start, int count, int after) {}

    @Override
    public void onTextChanged(CharSequence text, int start, int before, int count) {}

    @Override
    public void afterTextChanged(Editable text) {
      apps.getFilter().filter(text.toString().trim());
    }
  }

  // what the widget shows, from top to bottom, with the buttons to move it
  private void listOrder() {
    List<Integer> shown = new ArrayList<>();
    for (char block : look.order.toCharArray()) if (WeatherWidget.shows(look, block - '0')) shown.add(block - '0');
    String now = shown + " " + options[WeatherWidget.DATE];
    if (now.equals(ordered)) return;
    ordered = now;
    order.removeAllViews();
    order.setVisibility(shown.size() < 2 ? View.GONE : View.VISIBLE);
    order.addView(text(getString(R.string.widget_order), 13, MUTED, true));
    for (int i = 0; i < shown.size(); i++) {
      int block = shown.get(i);
      LinearLayout line = line(switch (block) {
        case WeatherWidget.WEATHER_BLOCK -> R.string.widget_content;
        case WeatherWidget.DATE_BLOCK -> options[WeatherWidget.DATE] > 0 ? R.string.widget_date : R.string.widget_events;
        case WeatherWidget.STEPS_BLOCK -> R.string.widget_steps;
        case WeatherWidget.MUSEUM_BLOCK -> R.string.museum;
        default -> R.string.widget_text;
      });
      int above = i > 0 ? shown.get(i - 1) : block;
      int below = i < shown.size() - 1 ? shown.get(i + 1) : block;
      line.addView(action("\u2191", R.string.museum_up, above != block, () -> swap(block, above)));
      line.addView(action("\u2193", R.string.museum_down, below != block, () -> swap(block, below)));
      order.addView(line);
    }
  }

  private void swap(int one, int other) {
    char a = (char) ('0' + one);
    char b = (char) ('0' + other);
    look.order = look.order.replace(a, 'x').replace(b, a).replace('x', b);
  }

  // the color of a part, between its name and its option
  private LinearLayout colored(LinearLayout line, int title, int part) {
    line.addView(swatch(title, WeatherWidget.PARTS + part), 1);
    return line;
  }

  // a round button with the color, which opens the palette
  private View swatch(int title, int index) {
    View swatch = new View(this);
    swatch.setTag(index);
    swatch.setLayoutParams(new LinearLayout.LayoutParams(dp(CONTROL), dp(CONTROL)));
    swatch.setContentDescription(getString(R.string.widget_color) + ": " + getString(title));
    swatch.setOnClickListener(view -> palette(title, index));
    swatches.add(swatch);
    return swatch;
  }

  private InsetDrawable disc(int color, int inset) {
    GradientDrawable disc = round(0xFF000000 | color, CONTROL);
    disc.setStroke(dp(2), MUTED);
    return new InsetDrawable(disc, dp(inset));
  }

  // every change shows in the preview at once; leaving without accepting takes it back
  private void palette(int title, int index) {
    int before = options[index];
    LinearLayout box = new LinearLayout(this);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setPadding(dp(GAP), dp(GAP / 2), dp(GAP), 0);
    LinearLayout colors = row();
    for (int color : SWATCHES) {
      View swatch = new View(this);
      swatch.setBackground(disc(color, 2));
      swatch.setContentDescription(String.format("#%06X", color));
      swatch.setOnClickListener(view -> {
        float[] hsv = hsv(color);
        hue.setProgress(Math.round(hsv[0]));
        saturation.setProgress(Math.round(hsv[1] * 100));
        brightness.setProgress(Math.round(hsv[2] * 100));
        set(index, color);
      });
      colors.addView(swatch, new LinearLayout.LayoutParams(0, dp(THUMBNAIL - 6), 1));
    }
    box.addView(colors);
    float[] hsv = hsv(WeatherWidget.color(options, index));
    IntConsumer mix = progress -> set(index, Color.HSVToColor(
        new float[] {hue.getProgress(), saturation.getProgress() / 100f, brightness.getProgress() / 100f}) & 0xFFFFFF);
    hue = slider(box, R.string.widget_hue, 360, Math.round(hsv[0]), mix);
    hue.setMaxHeight(dp(8));
    hue.setProgressTintList(null);
    GradientDrawable rainbow = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, RAINBOW);
    rainbow.setCornerRadius(dp(4));
    hue.setProgressDrawable(rainbow);
    saturation = slider(box, R.string.widget_saturation, 100, Math.round(hsv[1] * 100), mix);
    brightness = slider(box, R.string.brightness, 100, Math.round(hsv[2] * 100), mix);
    AlertDialog.Builder builder = new AlertDialog.Builder(this).setTitle(title).setView(box)
        .setPositiveButton(android.R.string.ok, null)
        .setNegativeButton(android.R.string.cancel, (dialog, button) -> set(index, before))
        .setOnCancelListener(dialog -> set(index, before));
    if (index != WeatherWidget.TINT) builder.setNeutralButton(R.string.widget_auto, (dialog, button) -> set(index, WeatherWidget.AUTO));
    AlertDialog dialog = builder.create();
    dialog.getWindow().setGravity(Gravity.BOTTOM); // clear of the preview
    dialog.getWindow().setDimAmount(0.2f);
    dialog.show();
  }

  private static float[] hsv(int color) {
    float[] hsv = new float[3];
    Color.colorToHSV(0xFF000000 | color, hsv);
    return hsv;
  }

  private void set(int index, int value) {
    options[index] = value;
    show();
  }

  private void askDesign() {
    if (look.museum.size() >= MOST_DESIGNS) {
      Toast.makeText(this, getString(R.string.museum_full, MOST_DESIGNS), Toast.LENGTH_LONG).show();
      return;
    }
    EditText link = new EditText(this);
    link.setHint(R.string.museum_hint);
    link.setSingleLine();
    link.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
    ClipData clip = getSystemService(ClipboardManager.class).getPrimaryClip();
    CharSequence copied = clip == null || clip.getItemCount() == 0 ? null : clip.getItemAt(0).getText();
    if (copied != null && copied.toString().contains("glyphmuseum.com/post/")) link.setText(copied);
    LinearLayout box = new LinearLayout(this);
    box.setPadding(dp(GAP), 0, dp(GAP), 0);
    box.addView(link, match());
    new AlertDialog.Builder(this).setTitle(R.string.museum).setMessage(R.string.museum_help).setView(box)
        .setPositiveButton(R.string.museum_add, (dialog, button) -> download(Museum.id(link.getText().toString())))
        .setNegativeButton(android.R.string.cancel, null)
        .setNeutralButton(R.string.museum_open, (dialog, button) -> open(Museum.SITE))
        .show();
  }

  private void download(int id) {
    if (id < 0) {
      Toast.makeText(this, R.string.museum_bad_link, Toast.LENGTH_LONG).show();
      return;
    }
    add.setEnabled(false);
    add.setText(R.string.searching);
    new Thread(() -> {
      Museum design = null;
      int error = 0;
      try {
        design = Museum.download(id);
      } catch (FileNotFoundException missing) {
        error = R.string.museum_missing;
      } catch (IOException offline) {
        error = R.string.offline;
      } catch (Exception changed) { // the site no longer answers as expected
        error = R.string.museum_missing;
      }
      Museum found = design;
      int message = error;
      runOnUiThread(() -> {
        add.setEnabled(true);
        add.setText(R.string.museum_add);
        if (found == null) {
          Toast.makeText(this, message, Toast.LENGTH_LONG).show();
          return;
        }
        look.museum.add(found);
        listDesigns();
        show();
      });
    }).start();
  }

  // each design with its credit, which opens the post, and the buttons to move it and remove it
  private void listDesigns() {
    designs.removeAllViews();
    for (int i = 0; i < look.museum.size(); i++) {
      int position = i;
      Museum design = look.museum.get(i);
      Face.Grid grid = Face.design(design.leds());
      int[] colors = Arrays.stream(grid.pixels()).map(level -> level << 24 | 0xFFFFFF).toArray();
      ImageView picture = new ImageView(this);
      picture.setImageBitmap(Bitmap.createScaledBitmap(
          Bitmap.createBitmap(colors, grid.columns(), grid.rows(), Bitmap.Config.ARGB_8888), dp(THUMBNAIL), dp(THUMBNAIL), false));
      LinearLayout line = row();
      line.addView(picture, new LinearLayout.LayoutParams(dp(THUMBNAIL), dp(THUMBNAIL)));
      TextView credit = text(design.title() + "\n" + design.credit(), 13, TEXT, false);
      credit.setPadding(dp(GAP / 2), dp(GAP / 2), 0, dp(GAP / 2));
      credit.setOnClickListener(view -> open(design.link()));
      line.addView(credit, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
      line.addView(action("\u2191", R.string.museum_up, position > 0, () -> Collections.swap(look.museum, position, position - 1)));
      line.addView(action("\u2193", R.string.museum_down, position < look.museum.size() - 1, () -> Collections.swap(look.museum, position, position + 1)));
      line.addView(action("\u2715", R.string.museum_remove, true, () -> look.museum.remove(position)));
      designs.addView(line, match());
    }
  }

  private TextView action(String symbol, int description, boolean enabled, Runnable change) {
    TextView button = text(symbol, 18, enabled ? TEXT : FIELD, true);
    button.setGravity(Gravity.CENTER);
    button.setContentDescription(getString(description));
    button.setEnabled(enabled);
    button.setLayoutParams(new LinearLayout.LayoutParams(dp(THUMBNAIL), dp(CONTROL)));
    button.setOnClickListener(view -> {
      change.run();
      listDesigns();
      show();
    });
    return button;
  }

  @Override
  public void beforeTextChanged(CharSequence text, int start, int count, int after) {}

  @Override
  public void onTextChanged(CharSequence text, int start, int before, int count) {}

  @Override
  public void afterTextChanged(Editable text) {
    look.text = text.toString().trim();
    show();
  }

  // returns the line with the name
  private LinearLayout percentage(LinearLayout parent, int title, int index) {
    int position = parent.getChildCount();
    slider(parent, title, 100, options[index], progress -> set(index, progress));
    return (LinearLayout) parent.getChildAt(position);
  }

  // the name and the value on one line, the slider below across the card
  private SeekBar slider(LinearLayout parent, int title, int max, int progress, IntConsumer changed) {
    LinearLayout line = line(title);
    TextView value = text(Integer.toString(progress), 14, MUTED, false);
    line.addView(value);
    parent.addView(line);
    SeekBar slider = new SeekBar(this);
    slider.setMax(max);
    slider.setProgress(progress);
    slider.setContentDescription(getString(title));
    slider.setProgressTintList(ColorStateList.valueOf(ACCENT));
    slider.setThumbTintList(ColorStateList.valueOf(TEXT));
    slider.setProgressBackgroundTintList(ColorStateList.valueOf(MUTED));
    slider.setPadding(dp(GAP / 2), 0, dp(GAP / 2), 0);
    slider.setOnSeekBarChangeListener(new Slide(value, changed));
    parent.addView(slider, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(CONTROL - 8)));
    return slider;
  }

  private LinearLayout line(int title) {
    LinearLayout line = row();
    line.setMinimumHeight(dp(CONTROL + 4));
    line.addView(text(getString(title), 15, TEXT, false), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
    return line;
  }

  private record Slide(TextView value, IntConsumer changed) implements SeekBar.OnSeekBarChangeListener {
    @Override
    public void onProgressChanged(SeekBar slider, int progress, boolean user) {
      value.setText(Integer.toString(progress));
      changed.accept(progress);
    }

    @Override
    public void onStartTrackingTouch(SeekBar slider) {}

    @Override
    public void onStopTrackingTouch(SeekBar slider) {}
  }

  private void show() {
    for (View swatch : swatches) swatch.setBackground(disc(WeatherWidget.color(options, (int) swatch.getTag()), 10));
    listOrder();
    Bitmap[] layers = WeatherWidget.bitmaps(this, look, ratio);
    new Canvas(layers[0]).drawBitmap(layers[1], 0, 0, null);
    preview.setImageBitmap(layers[0]);
  }
}
