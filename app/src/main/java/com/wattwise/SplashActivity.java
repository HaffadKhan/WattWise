package com.wattwise;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.wattwise.data.SettingsRepository;
import com.wattwise.util.Constants;

/**
 * Splash screen displayed for about 2 seconds.
 * Applies the saved theme and routes to Login or Main.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2000L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply saved theme mode before super.onCreate
        int mode = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
                .getInt(Constants.KEY_THEME_MODE, 0);
        if (mode == 1) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else if (mode == 2) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }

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