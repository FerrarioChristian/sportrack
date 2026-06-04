package it.unimib.icasiduso.sportrack.notifications;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

/**
 * Background worker responsible for executing scheduled notifications (Meals, Workouts, Goals).
 * Uses Android's WorkManager to guarantee execution even if the app is closed or the device reboots.
 */
public class ReminderWorker extends Worker {

    public static final String WORKER_TYPE_KEY = "worker_type";
    public static final String TYPE_MEAL = "meal_reminder";
    public static final String TYPE_WORKOUT = "workout_reminder";
    public static final String TYPE_GOAL_REFRESH = "goal_refresh";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    /**
     * Executes the background task. Checks user preferences to verify if the notification
     * is still enabled before dispatching it, and schedules the next occurrence.
     *
     * @return {@link Result#success()} if the task ran without crashing.
     */
    @NonNull
    @Override
    public Result doWork() {
        String type = getInputData().getString(WORKER_TYPE_KEY);
        if (type == null) return Result.failure();

        SharedPreferences prefs = getApplicationContext().getSharedPreferences("settings", Context.MODE_PRIVATE);

        switch (type) {
            case TYPE_MEAL:
                if (prefs.getBoolean("pref_meal_reminder", false)) {
                    NotificationHelper.sendMealReminder(getApplicationContext());
                    scheduleNext(getApplicationContext(), TYPE_MEAL, prefs.getString("pref_meal_time", "08:00"));
                }
                break;
            case TYPE_WORKOUT:
                if (prefs.getBoolean("pref_workout_reminder", false)) {
                    NotificationHelper.sendWorkoutReminder(getApplicationContext());
                    scheduleNext(getApplicationContext(), TYPE_WORKOUT, prefs.getString("pref_workout_time", "18:00"));
                }
                break;
            case TYPE_GOAL_REFRESH:
                if (prefs.getBoolean("pref_goal_refresh", false)) {
                    // This is scheduled daily but only notifies if > 90 days
                    long lastInterview = prefs.getLong("last_interview_timestamp", 0);
                    if (lastInterview > 0) {
                        long daysPassed = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - lastInterview);
                        if (daysPassed >= 90) {
                            NotificationHelper.sendGoalRefreshReminder(getApplicationContext());
                            // Reset local pref to prevent spamming, wait for user to actually do the interview
                            prefs.edit().putLong("last_interview_timestamp", System.currentTimeMillis()).apply();
                        }
                    }
                    // Reschedule for tomorrow
                    scheduleNext(getApplicationContext(), TYPE_GOAL_REFRESH, "10:00"); // arbitrary default time for system checks
                }
                break;
        }

        return Result.success();
    }

    /**
     * Schedules the next exact execution for this type of reminder.
     * Calculates the time delay from now until the specified target time.
     *
     * @param context The application context.
     * @param type The type of worker (e.g. {@link #TYPE_MEAL}).
     * @param timeString The target time in "HH:MM" format.
     */
    public static void scheduleNext(Context context, String type, String timeString) {
        String[] parts = timeString.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        Calendar now = Calendar.getInstance();
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, hour);
        next.set(Calendar.MINUTE, minute);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);

        if (now.after(next) || now.compareTo(next) == 0) {
            next.add(Calendar.DAY_OF_YEAR, 1);
        }

        long delay = next.getTimeInMillis() - now.getTimeInMillis();

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(new androidx.work.Data.Builder().putString(WORKER_TYPE_KEY, type).build())
                .addTag(type)
                .build();

        WorkManager.getInstance(context).enqueueUniqueWork(
                type,
                androidx.work.ExistingWorkPolicy.REPLACE,
                request
        );
    }
}
