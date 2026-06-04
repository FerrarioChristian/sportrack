package it.unimib.icasiduso.sportrack;

import android.app.Application;
import android.content.res.Resources;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;

import com.google.firebase.database.FirebaseDatabase;

public class App extends Application {
    private static final String TAG = " SporTrackApp";
    private static App INSTANCE;
    private static Resources res;

    public static App getInstance() {
        return INSTANCE;
    }

    public static Resources getRes() {
        return res;
    }

    public static void setRes(Resources res) {
        App.res = res;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        INSTANCE = this;
        
        android.content.SharedPreferences prefs = getSharedPreferences("settings", android.content.Context.MODE_PRIVATE);
        
        // Theme
        boolean isDarkMode = prefs.getBoolean("dark_mode", false);
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                isDarkMode ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);

        // Language
        String lang = prefs.getString("language", "en");
        java.util.Locale locale = new java.util.Locale(lang);
        android.content.res.Configuration config = new android.content.res.Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
        
        res = getResources();

        FirebaseApp.initializeApp(this);

        FirebaseDatabase.getInstance().setPersistenceEnabled(true);

        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
        firebaseAppCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance());

        firebaseAppCheck.getAppCheckToken(false).addOnSuccessListener(tokenResponse -> {
            Log.d(TAG, "App Check Token: " + tokenResponse.getToken());
        }).addOnFailureListener(e -> {
            Log.e(TAG, "App Check error: " + e.getMessage());
        });

        it.unimib.icasiduso.sportrack.notifications.NotificationHelper.createNotificationChannels(this);
    }
}
