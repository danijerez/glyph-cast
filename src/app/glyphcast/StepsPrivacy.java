package app.glyphcast;

import android.os.Bundle;
import android.widget.TextView;

// What the app does with the steps. Android opens it from the permission screen, and refuses the permission without it.
public class StepsPrivacy extends Screen {
  @Override
  protected void onCreate(Bundle state) {
    super.onCreate(state);
    TextView privacy = text(getString(R.string.steps_privacy), 16, TEXT, false);
    privacy.setBackgroundColor(BACKGROUND);
    privacy.setPadding(dp(GAP * 2), dp(GAP * 5), dp(GAP * 2), dp(GAP * 2));
    setContentView(privacy);
  }
}
