package app.glyphcast;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.health.connect.AggregateRecordsRequest;
import android.health.connect.AggregateRecordsResponse;
import android.health.connect.HealthConnectException;
import android.health.connect.HealthConnectManager;
import android.health.connect.HealthPermissions;
import android.health.connect.TimeInstantRangeFilter;
import android.health.connect.datatypes.StepsRecord;
import android.os.OutcomeReceiver;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

// Today's steps, from Health Connect: Android counts them itself once an app may read them.
class Steps implements OutcomeReceiver<AggregateRecordsResponse<Long>, HealthConnectException> {
  static final String BACKGROUND = "android.permission.health.READ_HEALTH_DATA_IN_BACKGROUND"; // newer than the SDK we build with
  static final String[] PERMISSIONS = {HealthPermissions.READ_STEPS, BACKGROUND};
  private static final String COUNT = "steps";
  private static final String DAY = "steps_day";
  private static final String WALKING = "steps_walking"; // when the last walk was seen
  private static final Duration RECENT = Duration.ofMinutes(5); // Android saves the steps in batches, a minute or more apart
  private static final int WALK = 40; // steps in that time
  private static final Duration POSE = Duration.ofMinutes(10); // how long the figure stays bright without news
  private static final int TIMEOUT = 4; // seconds; a receiver has 10 for the two reads

  private final CompletableFuture<Long> count = new CompletableFuture<>();

  @Override
  public void onResult(AggregateRecordsResponse<Long> response) {
    Long total = response.get(StepsRecord.STEPS_COUNT_TOTAL);
    count.complete(total == null ? 0 : total);
  }

  @Override
  public void onError(HealthConnectException error) {
    count.completeExceptionally(error);
  }

  static boolean allowed(Context context, String permission) {
    return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
  }

  static int today(Context context) {
    SharedPreferences prefs = Weather.prefs(context);
    return prefs.getLong(DAY, 0) == LocalDate.now().toEpochDay() ? prefs.getInt(COUNT, 0) : 0;
  }

  static boolean walking(Context context) {
    return Math.abs(System.currentTimeMillis() - Weather.prefs(context).getLong(WALKING, 0)) < POSE.toMillis();
  }

  // not on the main thread; keeps the last count when it cannot be read
  static void refresh(Context context) {
    if (!allowed(context, HealthPermissions.READ_STEPS)) return;
    try {
      Instant now = Instant.now();
      LocalDate day = LocalDate.now();
      long today = read(context, day.atStartOfDay(ZoneId.systemDefault()).toInstant(), now);
      boolean walking = read(context, now.minus(RECENT), now) >= WALK;
      Weather.prefs(context).edit().putInt(COUNT, (int) today).putLong(DAY, day.toEpochDay())
          .putLong(WALKING, walking ? now.toEpochMilli() : 0).apply();
    } catch (Exception error) {
      android.util.Log.w("GlyphCast", "No steps", error);
    }
  }

  private static long read(Context context, Instant from, Instant to) throws Exception {
    Steps steps = new Steps();
    context.getSystemService(HealthConnectManager.class).aggregate(
        new AggregateRecordsRequest.Builder<Long>(new TimeInstantRangeFilter.Builder().setStartTime(from).setEndTime(to).build())
            .addAggregationType(StepsRecord.STEPS_COUNT_TOTAL).build(), Runnable::run, steps);
    return steps.count.get(TIMEOUT, TimeUnit.SECONDS);
  }
}
