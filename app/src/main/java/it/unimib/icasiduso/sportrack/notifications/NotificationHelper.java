package it.unimib.icasiduso.sportrack.notifications;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.main.MainActivity;

/**
 * Utility class to manage and dispatch local system notifications.
 * Handles the creation of Android Notification Channels (required from API 26+)
 * and formatting of intents.
 */
public class NotificationHelper {

    public static final String CHANNEL_REMINDERS_ID = "channel_reminders";
    public static final String CHANNEL_SYSTEM_ID = "channel_system";

    /**
     * Initializes the notification channels. Should be called early in the application lifecycle
     * (e.g., in Application.onCreate or MainActivity.onCreate).
     *
     * @param context The application context.
     */
    public static void createNotificationChannels(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                // Reminders Channel
                NotificationChannel reminderChannel = new NotificationChannel(
                        CHANNEL_REMINDERS_ID,
                        "Daily Reminders",
                        NotificationManager.IMPORTANCE_DEFAULT
                );
                reminderChannel.setDescription("Notifications for meals and workouts");
                manager.createNotificationChannel(reminderChannel);

                // System Alerts Channel
                NotificationChannel systemChannel = new NotificationChannel(
                        CHANNEL_SYSTEM_ID,
                        "System Alerts",
                        NotificationManager.IMPORTANCE_DEFAULT
                );
                systemChannel.setDescription("Important system notifications like Goal Refresh");
                manager.createNotificationChannel(systemChannel);
            }
        }
    }

    public static void sendMealReminder(Context context) {
        sendNotification(context, CHANNEL_REMINDERS_ID, 1001, "Meal Prep Reminder", "Remember to prepare your meals for today!");
    }

    public static void sendWorkoutReminder(Context context) {
        sendNotification(context, CHANNEL_REMINDERS_ID, 1002, "Workout Reminder", "It's time for your daily workout session!");
    }

    public static void sendGoalRefreshReminder(Context context) {
        sendNotification(context, CHANNEL_SYSTEM_ID, 1003, "Goal Refresh Time!", "It's been 90 days! Time to review and update your fitness goals.");
    }

    /**
     * Builds and dispatches the actual notification to the system tray.
     * Checks for the Android 13+ POST_NOTIFICATIONS permission before dispatching.
     */
    private static void sendNotification(Context context, String channelId, int notificationId, String title, String text) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(notificationId, builder.build());
    }
}
