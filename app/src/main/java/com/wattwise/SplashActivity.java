package com.wattwise;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

import com.wattwise.data.SettingsRepository;
import com.wattwise.util.Constants;

/**
 * Splash screen displayed for about 2 seconds.
 * Routes to Login if not logged in, or Main if session exists.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2000L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE);
            boolean loggedIn = prefs.getBoolean(Constants.KEY_LOGGED_IN, false);
            long userId = prefs.getLong(Constants.KEY_USER_ID, -1);

            Intent intent;
            if (loggedIn && userId != -1) {
                SettingsRepository settingsRepo = new SettingsRepository(this);
                if (settingsRepo.hasProfile(userId)) {
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                } else {
                    // User exists but profile setup not done yet
                    intent = new Intent(SplashActivity.this, LoginActivity.class);
                }
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, SPLASH_DELAY_MS);
    }
}