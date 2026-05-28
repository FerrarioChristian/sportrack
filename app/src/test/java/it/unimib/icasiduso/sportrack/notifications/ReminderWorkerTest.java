package it.unimib.icasiduso.sportrack.notifications;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;
import androidx.work.Data;
import androidx.work.ListenableWorker;
import androidx.work.testing.TestWorkerBuilder;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Unit tests for {@link ReminderWorker}.
 * This class demonstrates testing of Android background tasks using WorkManager's testing APIs.
 * It uses Robolectric to provide the Android Context and SharedPreferences needed by the Worker.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class ReminderWorkerTest {

    private Context context;
    private Executor executor;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        executor = Executors.newSingleThreadExecutor();
        androidx.work.testing.WorkManagerTestInitHelper.initializeTestWorkManager(context);
    }

    /**
     * Verifies that if the Worker is triggered without proper input data (missing type),
     * it correctly aborts and returns a failure result.
     */
    @Test
    public void testDoWork_withoutType_returnsFailure() {
        Data inputData = new Data.Builder().build();

        ReminderWorker worker =
                TestWorkerBuilder.from(context, ReminderWorker.class, executor)
                        .setInputData(inputData)
                        .build();

        ListenableWorker.Result result = worker.doWork();

        assertEquals(ListenableWorker.Result.failure(), result);
    }

    /**
     * Tests the scenario where the worker is triggered correctly, but the user has disabled
     * notifications in the app settings (SharedPreferences). The worker should finish successfully
     * without actually firing a notification.
     */
    @Test
    public void testDoWork_withMealTypeAndPrefsDisabled_returnsSuccessButNoNotification() {
        // By default preferences are false
        Data inputData = new Data.Builder()
                .putString(ReminderWorker.WORKER_TYPE_KEY, ReminderWorker.TYPE_MEAL)
                .build();

        ReminderWorker worker =
                TestWorkerBuilder.from(context, ReminderWorker.class, executor)
                        .setInputData(inputData)
                        .build();

        ListenableWorker.Result result = worker.doWork();

        assertEquals(ListenableWorker.Result.success(), result);
    }

    @Test
    public void testDoWork_withMealTypeAndPrefsEnabled_returnsSuccess() {
        SharedPreferences prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
        prefs.edit().putBoolean("pref_meal_reminder", true).apply();

        Data inputData = new Data.Builder()
                .putString(ReminderWorker.WORKER_TYPE_KEY, ReminderWorker.TYPE_MEAL)
                .build();

        ReminderWorker worker =
                TestWorkerBuilder.from(context, ReminderWorker.class, executor)
                        .setInputData(inputData)
                        .build();

        ListenableWorker.Result result = worker.doWork();

        assertEquals(ListenableWorker.Result.success(), result);
    }
}
