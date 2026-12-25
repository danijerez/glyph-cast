package app.glyphcast;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

// The look shared by the app's screens, built in code.
abstract class Screen extends Activity {
  static final int BACKGROUND = Color.BLACK;
  static final int CARD = 0xFF141414;
  static final int FIELD = 0xFF222222;
  static final int TEXT = Color.WHITE;
  static final int MUTED = 0xFF8C8C8C;
  static final int ACCENT = 0xFFD71921;
  static final int GAP = 16;
  static final int RADIUS = 20;
  static final int CONTROL = 48;

  // a button with the chosen option, which opens the list
  TextView picker(int title, int options, IntSupplier current, IntConsumer picked) {
    String[] names = getResources().getStringArray(options);
    TextView chip = chip(names[current.getAsInt()]);
    chip.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_expand, 0);
    chip.setCompoundDrawableTintList(ColorStateList.valueOf(MUTED));
    chip.setCompoundDrawablePadding(dp(6));
    chip.setOnClickListener(view -> new AlertDialog.Builder(this).setTitle(title)
        .setSingleChoiceItems(names, current.getAsInt(), (dialog, index) -> {
          picked.accept(index);
          chip.setText(names[index]);
          dialog.dismiss();
        }).show());
    return chip;
  }

  TextView chip(String label) {
    TextView chip = text(label, 14, TEXT, true);
    chip.setGravity(Gravity.CENTER);
    chip.setPadding(dp(14), 0, dp(14), 0);
    chip.setMinHeight(dp(CONTROL - 6));
    chip.setBackground(round(FIELD, CONTROL / 2));
    return chip;
  }

  LinearLayout card() {
    LinearLayout card = new LinearLayout(this);
    card.setOrientation(LinearLayout.VERTICAL);
    card.setBackground(round(CARD, RADIUS));
    card.setPadding(dp(GAP), dp(GAP - 4), dp(GAP), dp(GAP - 4));
    return card;
  }

  LinearLayout row() {
    LinearLayout row = new LinearLayout(this);
    row.setGravity(Gravity.CENTER_VERTICAL);
    return row;
  }

  TextView text(String value, int size, int color, boolean bold) {
    TextView view = new TextView(this);
    view.setText(value);
    view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
    view.setTextColor(color);
    if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
    return view;
  }

  GradientDrawable round(int color, int radius) {
    GradientDrawable shape = new GradientDrawable();
    shape.setColor(color);
    shape.setCornerRadius(dp(radius));
    return shape;
  }

  LinearLayout.LayoutParams match() {
    return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
  }

  LinearLayout.LayoutParams margins(LinearLayout.LayoutParams params, int top) {
    params.topMargin = dp(top);
    return params;
  }

  void open(String link) {
    try {
      startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
    } catch (ActivityNotFoundException missing) {
      Toast.makeText(this, link, Toast.LENGTH_LONG).show();
    }
  }

  int dp(int value) {
    return Math.round(value * getResources().getDisplayMetrics().density);
  }
}
