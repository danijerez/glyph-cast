package app.glyphcast;

import android.app.job.JobParameters;
import android.app.job.JobService;

// Downloads the weather for the widget; Weather.refresh redraws it.
public class WidgetJob extends JobService {
  @Override
  public boolean onStartJob(JobParameters job) {
    new Thread(() -> jobFinished(job, !Weather.refresh(this))).start(); // offline: try again later
    return true;
  }

  @Override
  public boolean onStopJob(JobParameters job) {
    return true;
  }
}
