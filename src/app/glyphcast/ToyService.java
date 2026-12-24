package app.glyphcast;

import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.hardware.SensorManager;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.util.Log;
import com.nothing.ketchum.Glyph;
import com.nothing.ketchum.GlyphException;
import com.nothing.ketchum.GlyphMatrixManager;
import com.nothing.ketchum.GlyphToy;

public class ToyService extends Service implements GlyphMatrixManager.Callback {
  private final Handler handler = new Handler(Looper.getMainLooper(), this::onMessage);
  private final Messenger messenger = new Messenger(handler);
  private final Ticker ticker = new Ticker();
  private GlyphMatrixManager manager;
  private boolean connected;
  private static final long DETAIL = 5000;
  private static final int MATRIX_MAX = 4095; // the matrix takes 12-bit levels
  private final Runnable animate = this::render;
  private final SharedPreferences.OnSharedPreferenceChangeListener changed = (prefs, key) -> {
    if (Weather.POCKET.equals(key)) watchPocket();
    handler.removeCallbacks(animate); // one weather update changes many keys: draw once
    handler.post(animate);
  };
  private final Runnable hideDetail = () -> {
    detail = false;
    render();
  };
  private Pocket pocket;
  private boolean fetching;
  private boolean detail;

  @Override
  public IBinder onBind(Intent intent) {
    IntentFilter filter = new IntentFilter(Intent.ACTION_TIME_TICK);
    filter.addAction(Intent.ACTION_TIME_CHANGED);
    filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
    filter.addAction(Intent.ACTION_SCREEN_ON); // start or stop the icon animation with the screen
    filter.addAction(Intent.ACTION_SCREEN_OFF);
    filter.addAction(BatteryManager.ACTION_CHARGING); // start or stop the battery sweep with the charger
    filter.addAction(BatteryManager.ACTION_DISCHARGING);
    registerReceiver(ticker, filter);
    Weather.prefs(this).registerOnSharedPreferenceChangeListener(changed);
    pocket = new Pocket(getSystemService(SensorManager.class), this::render);
    watchPocket();
    manager = GlyphMatrixManager.getInstance(getApplicationContext());
    manager.init(this);
    return messenger.getBinder();
  }

  @Override
  public boolean onUnbind(Intent intent) {
    unregisterReceiver(ticker);
    handler.removeCallbacks(animate);
    handler.removeCallbacks(hideDetail);
    pocket.stop();
    Weather.prefs(this).unregisterOnSharedPreferenceChangeListener(changed);
    connected = false;
    manager.turnOff();
    manager.unInit();
    manager = null;
    return false;
  }

  @Override
  public void onServiceConnected(ComponentName name) {
    handler.post(() -> {
      if (manager == null) return;
      manager.register(Glyph.DEVICE_23112);
      connected = true;
      tick();
    });
  }

  @Override
  public void onServiceDisconnected(ComponentName name) {
    connected = false;
  }

  private void watchPocket() {
    if (Weather.prefs(this).getBoolean(Weather.POCKET, true)) pocket.start();
    else pocket.stop();
  }

  void tick() {
    pocket.check();
    render();
    if (fetching || !Weather.stale(this)) return;
    fetching = true;
    new Thread(() -> {
      Weather.refresh(this);
      handler.post(() -> {
        fetching = false;
        render();
      });
    }).start();
  }

  private boolean onMessage(Message message) {
    if (message.what != GlyphToy.MSG_GLYPH_TOY) return false;
    String event = message.getData().getString(GlyphToy.MSG_GLYPH_TOY_DATA);
    if (GlyphToy.EVENT_AOD.equals(event)) tick();
    if (GlyphToy.EVENT_CHANGE.equals(event) && Weather.fresh(this)) {
      detail = true;
      render();
      handler.removeCallbacks(hideDetail);
      handler.postDelayed(hideDetail, DETAIL);
    }
    return true;
  }

  private void render() {
    handler.removeCallbacks(animate);
    if (!connected) return;
    Weather.Frame frame = pocket.inside() ? new Weather.Frame(new int[Face.SIZE * Face.SIZE], 0)
        : detail ? new Weather.Frame(Weather.detail(this), 0) : Weather.frame(this);
    if (frame.next() > 0) handler.postDelayed(animate, frame.next());
    int[] levels = frame.pixels();
    for (int i = 0; i < levels.length; i++) levels[i] = levels[i] * MATRIX_MAX / 255;
    try {
      manager.setMatrixFrame(levels);
    } catch (GlyphException | RuntimeException rejected) {
      Log.w("GlyphCast", "Frame rejected", rejected);
    }
  }
}
