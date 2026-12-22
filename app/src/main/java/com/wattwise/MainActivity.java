package com.wattwise;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.wattwise.ui.AppliancesFragment;
import com.wattwise.ui.DailyEntryFragment;
import com.wattwise.ui.DashboardFragment;
import com.wattwise.ui.ReportsFragment;
import com.wattwise.ui.TipsFragment;
import com.wattwise.util.Constants;

/**
 * Main host activity with bottom navigation.
 * Applies the saved theme mode on startup.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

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
        setContentView(R.layout.activity_main);

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new DashboardFragment());
            } else if (id == R.id.nav_add) {
                loadFragment(new DailyEntryFragment());
            } else if (id == R.id.nav_reports) {
                loadFragment(new ReportsFragment());
            } else if (id == R.id.nav_devices) {
                loadFragment(new AppliancesFragment());
            } else if (id == R.id.nav_tips) {
                loadFragment(new TipsFragment());
            }
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentContainer, fragment);
        transaction.commit();
    }
}