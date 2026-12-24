package app.glyphcast;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

// The options of one widget: opened when it is added, and from the edit button of its long press menu.
public class WidgetSettings extends Screen implements SeekBar.OnSeekBarChangeListener {
  private static final int WALLPAPER = 0xFF5F7390; // behind the preview, to tell the background apart
  private static final int PREVIEW = 200;
  private static final int[] RAINBOW = {0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000};
  private int[] options;
  private float ratio;
  private ImageView preview;
  private LinearLayout custom;
  private LinearLayout steps;
  private SeekBar transparency;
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
    options = WeatherWidget.options(this, id);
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
    content.addView(option(R.string.widget_content, R.array.widget_contents, WeatherWidget.CONTENT));
    content.addView(option(R.string.widget_date, R.array.widget_dates, WeatherWidget.DATE));
    content.addView(option(R.string.widget_events, R.array.widget_events, WeatherWidget.EVENTS));
    steps = option(R.string.widget_steps, R.array.widget_steps, WeatherWidget.STEPS);
    content.addView(steps);
    list.addView(content, margins(match(), GAP));
    LinearLayout background = card();
    background.addView(option(R.string.widget_background, R.array.widget_backgrounds, WeatherWidget.FRAME));
    transparency = slider(background, R.string.widget_transparency, 100, options[WeatherWidget.TRANSPARENCY]);
    list.addView(background, margins(match(), GAP));
    LinearLayout dots = card();
    dots.addView(option(R.string.widget_shape, R.array.widget_shapes, WeatherWidget.SHAPE));
    dots.addView(option(R.string.widget_color, R.array.widget_colors, WeatherWidget.COLOR));
    float[] hsv = new float[3];
    Color.colorToHSV(options[WeatherWidget.CUSTOM], hsv);
    custom = new LinearLayout(this);
    custom.setOrientation(LinearLayout.VERTICAL);
    hue = slider(custom, R.string.widget_hue, 360, Math.round(hsv[0]));
    hue.setMaxHeight(dp(8));
    hue.setProgressTintList(null);
    GradientDrawable rainbow = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, RAINBOW);
    rainbow.setCornerRadius(dp(4));
    hue.setProgressDrawable(rainbow);
    saturation = slider(custom, R.string.widget_saturation, 100, Math.round(hsv[1] * 100));
    brightness = slider(custom, R.string.brightness, 100, Math.round(hsv[2] * 100));
    dots.addView(custom);
    list.addView(dots, margins(match(), GAP));
    ScrollView scroll = new ScrollView(this);
    scroll.addView(list);
    page.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

    TextView save = text(getString(R.string.widget_save), 15, BACKGROUND, true);
    save.setGravity(Gravity.CENTER);
    save.setBackground(round(TEXT, CONTROL / 2));
    save.setOnClickListener(view -> {
      if (!WeatherWidget.useful(options)) {
        Toast.makeText(this, R.string.widget_empty, Toast.LENGTH_LONG).show();
        return;
      }
      WeatherWidget.save(this, id, options);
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
    line.addView(picker(title, names, () -> options[index], picked -> {
      options[index] = picked;
      show();
      if (index == WeatherWidget.STEPS && picked > 0) requestPermissions(Steps.PERMISSIONS, 0);
    }));
    return line;
  }

  @Override
  public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
    if (!Steps.allowed(this, Steps.PERMISSIONS[0])) {
      options[WeatherWidget.STEPS] = 0;
      ((TextView) steps.getChildAt(1)).setText(getResources().getStringArray(R.array.widget_steps)[0]);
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

  // the name and the value on one line, the slider below across the card
  private SeekBar slider(LinearLayout parent, int title, int max, int progress) {
    LinearLayout line = line(title);
    TextView value = text(Integer.toString(progress), 14, MUTED, false);
    line.addView(value);
    parent.addView(line);
    SeekBar slider = new SeekBar(this);
    slider.setMax(max);
    slider.setProgress(progress);
    slider.setTag(value);
    slider.setContentDescription(getString(title));
    slider.setProgressTintList(ColorStateList.valueOf(ACCENT));
    slider.setThumbTintList(ColorStateList.valueOf(TEXT));
    slider.setProgressBackgroundTintList(ColorStateList.valueOf(MUTED));
    slider.setPadding(dp(GAP / 2), 0, dp(GAP / 2), 0);
    slider.setOnSeekBarChangeListener(this);
    parent.addView(slider, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(CONTROL - 8)));
    return slider;
  }

  private LinearLayout line(int title) {
    LinearLayout line = row();
    line.setMinimumHeight(dp(CONTROL + 4));
    line.addView(text(getString(title), 15, TEXT, false), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
    return line;
  }

  @Override
  public void onProgressChanged(SeekBar slider, int progress, boolean user) {
    ((TextView) slider.getTag()).setText(Integer.toString(progress));
    if (slider == transparency) options[WeatherWidget.TRANSPARENCY] = progress;
    else options[WeatherWidget.CUSTOM] = Color.HSVToColor(
        new float[] {hue.getProgress(), saturation.getProgress() / 100f, brightness.getProgress() / 100f}) & 0xFFFFFF;
    show();
  }

  @Override
  public void onStartTrackingTouch(SeekBar slider) {}

  @Override
  public void onStopTrackingTouch(SeekBar slider) {}

  private void show() {
    custom.setVisibility(options[WeatherWidget.COLOR] < WeatherWidget.COLORS.length ? View.GONE : View.VISIBLE);
    preview.setImageBitmap(WeatherWidget.bitmap(this, options, ratio));
  }
}
