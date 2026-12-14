package com.wattwise;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.wattwise.ui.DailyEntryFragment;
import com.wattwise.ui.DashboardFragment;
import com.wattwise.ui.DevicesPlaceholderFragment;
import com.wattwise.ui.ReportsPlaceholderFragment;
import com.wattwise.ui.TipsPlaceholderFragment;

/**
 * Main host activity with bottom navigation.
 * Switches between Dashboard, Daily Entry, Reports, Devices, and Tips.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new DashboardFragment());
            } else if (id == R.id.nav_add) {
                loadFragment(new DailyEntryFragment());
            } else if (id == R.id.nav_reports) {
                loadFragment(new ReportsPlaceholderFragment());
            } else if (id == R.id.nav_devices) {
                loadFragment(new DevicesPlaceholderFragment());
            } else if (id == R.id.nav_tips) {
                loadFragment(new TipsPlaceholderFragment());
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