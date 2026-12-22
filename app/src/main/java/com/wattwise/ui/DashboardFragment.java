package com.wattwise.ui;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.wattwise.MainActivity;
import com.wattwise.R;
import com.wattwise.data.ReadingRepository;
import com.wattwise.data.SettingsRepository;
import com.wattwise.data.UserRepository;
import com.wattwise.logic.BillCalculator;
import com.wattwise.logic.BudgetService;
import com.wattwise.logic.ComparisonService;
import com.wattwise.logic.ForecastEngine;
import com.wattwise.logic.SlabAdvisor;
import com.wattwise.model.BillSummary;
import com.wattwise.model.ChargeConfig;
import com.wattwise.model.MeterReading;
import com.wattwise.model.Tariff;
import com.wattwise.model.User;
import com.wattwise.util.Constants;
import com.wattwise.util.CycleHelper;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Dashboard screen wired to repositories and logic classes.
 * Header includes profile avatar, settings, theme toggle, and streak chip.
 */
public class DashboardFragment extends Fragment {

    private TextView tvGreeting, tvUserName, tvEstimatedDate, tvEstimatedBill, tvBudget, tvForecast;
    private TextView tvUnitsUsed, tvToday, tvDailyAverage, tvVsLast;
    private TextView tvAlertBanner, tvSlabWarning, tvStreak, tvThemeToggle;
    private TextView tvProfileAvatar, tvCycleProgress;
    private View tvSlabWarningBox, tvStreakBox;
    private BudgetRingView budgetRing;

    private ReadingRepository readingRepository;
    private SettingsRepository settingsRepository;
    private UserRepository userRepository;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        readingRepository = new ReadingRepository(requireContext());
        settingsRepository = new SettingsRepository(requireContext());
        userRepository = new UserRepository(requireContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        userId = prefs.getLong(Constants.KEY_USER_ID, -1);

        bindViews(view);
        setDynamicGreeting();
        updateThemeIcon();
        loadDashboardData();

        tvProfileAvatar.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new ProfileFragment())
                        .addToBackStack(null)
                        .commit());

        view.findViewById(R.id.tvSettingsLink).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new SettingsFragment())
                        .addToBackStack(null)
                        .commit());

        tvThemeToggle.setOnClickListener(v -> toggleTheme());

        view.findViewById(R.id.cardAddReading).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                com.google.android.material.bottomnavigation.BottomNavigationView nav =
                        getActivity().findViewById(R.id.bottomNav);
                nav.setSelectedItemId(R.id.nav_add);
            }
        });
    }

    private void bindViews(View view) {
        tvProfileAvatar = view.findViewById(R.id.tvProfileAvatar);
        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvUserName = view.findViewById(R.id.tvUserName);
        tvEstimatedDate = view.findViewById(R.id.tvEstimatedDate);
        tvEstimatedBill = view.findViewById(R.id.tvEstimatedBill);
        tvBudget = view.findViewById(R.id.tvBudget);
        tvForecast = view.findViewById(R.id.tvForecast);
        tvUnitsUsed = view.findViewById(R.id.tvUnitsUsed);
        tvToday = view.findViewById(R.id.tvToday);
        tvDailyAverage = view.findViewById(R.id.tvDailyAverage);
        tvVsLast = view.findViewById(R.id.tvVsLast);
        tvAlertBanner = view.findViewById(R.id.tvAlertBanner);
        tvSlabWarning = view.findViewById(R.id.tvSlabWarning);
        tvSlabWarningBox = view.findViewById(R.id.tvSlabWarningBox);
        tvStreak = view.findViewById(R.id.tvStreak);
        tvStreakBox = view.findViewById(R.id.tvStreakBox);
        tvThemeToggle = view.findViewById(R.id.tvThemeToggle);
        tvCycleProgress = view.findViewById(R.id.tvCycleProgress);
        budgetRing = view.findViewById(R.id.budgetRing);
    }

    private void setDynamicGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour >= 5 && hour < 12) {
            greeting = "Good morning,";
        } else if (hour >= 12 && hour < 17) {
            greeting = "Good afternoon,";
        } else if (hour >= 17 && hour < 21) {
            greeting = "Good evening,";
        } else {
            greeting = "Good night,";
        }
        tvGreeting.setText(greeting);
    }

    private void updateThemeIcon() {
        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        int mode = prefs.getInt(Constants.KEY_THEME_MODE, 0);
        tvThemeToggle.setText(mode == 2 ? "☀" : "🌙");
    }

    private void toggleTheme() {
        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        int mode = prefs.getInt(Constants.KEY_THEME_MODE, 0);
        int next;
        if (mode == 2) {
            next = 1; // dark -> light
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            next = 2; // light/system -> dark
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
        prefs.edit().putInt(Constants.KEY_THEME_MODE, next).apply();
        if (getActivity() != null) {
            getActivity().recreate();
        }
    }

    private void loadDashboardData() {
        if (userId == -1) return;

        User user = userRepository.findById(userId);
        if (user != null) {
            tvUserName.setText(user.getName());
            tvProfileAvatar.setText(getInitials(user.getName()));
        }

        int billingDay = settingsRepository.getBillingDay(userId);
        double budget = settingsRepository.getMonthlyBudget(userId);
        double alertThreshold = settingsRepository.getAlertThresholdPct(userId);
        double load = settingsRepository.getSanctionedLoad(userId);
        List<Tariff> slabs = settingsRepository.getSlabs(userId);
        ChargeConfig config = settingsRepository.getChargeConfig(userId);

        String startIso = CycleHelper.cycleStartIso(billingDay);
        String endIso = CycleHelper.todayIso();
        List<MeterReading> cycleReadings = readingRepository.findByDateRange(userId, startIso, endIso);

        double cycleUnits = 0;
        for (MeterReading r : cycleReadings) {
            cycleUnits += r.getUnitsSinceLast();
        }

        MeterReading latest = readingRepository.findLatest(userId);
        double todayUnits = latest != null ? latest.getUnitsSinceLast() : 0;

        int daysElapsed = CycleHelper.daysElapsedInCycle(billingDay);
        int totalCycleDays = CycleHelper.cycleDays(billingDay);

        ForecastEngine forecastEngine = new ForecastEngine();
        double dailyAvg = forecastEngine.dailyAverage(cycleUnits, daysElapsed);

        BillCalculator calculator = new BillCalculator();
        BillSummary currentBill = calculator.calculate(cycleUnits, load, 0, slabs, config);
        BillSummary forecastBill = forecastEngine.forecastBill(
                cycleUnits, daysElapsed, totalCycleDays, load, 0, slabs, config);

        tvEstimatedDate.setText(CycleHelper.todayFriendly() + " – Estimated bill");
        tvEstimatedBill.setText("Rs " + String.format(Locale.US, "%,.0f", currentBill.getPayableAmount()));
        tvBudget.setText("Budget: Rs " + String.format(Locale.US, "%,.0f", budget));
        tvForecast.setText("Forecast cycle end: Rs "
                + String.format(Locale.US, "%,.0f", forecastBill.getPayableAmount()));

        BudgetService budgetService = new BudgetService();
        double budgetPct = budgetService.budgetPercent(currentBill.getPayableAmount(), budget);
        budgetRing.setPercent((float) Math.min(100, budgetPct));

        tvUnitsUsed.setText(String.format(Locale.US, "%.0f kWh", cycleUnits));
        tvToday.setText(String.format(Locale.US, "%.0f kWh", todayUnits));
        tvDailyAverage.setText(String.format(Locale.US, "%.1f kWh", dailyAvg));

        ComparisonService comparisonService = new ComparisonService();
        double diffPct = comparisonService.percentDifference(forecastBill.getUnits(), 0);
        tvVsLast.setText(String.format(Locale.US, "%+.1f%%", diffPct));

        if (dailyAvg > 0 && todayUnits > dailyAvg * (1 + alertThreshold / 100.0)) {
            double overPct = ((todayUnits - dailyAvg) / dailyAvg) * 100.0;
            tvAlertBanner.setVisibility(View.VISIBLE);
            tvAlertBanner.setText(String.format(Locale.US,
                    "⚠ Today's usage is %.0f%% above your daily average", overPct));
        } else {
            tvAlertBanner.setVisibility(View.GONE);
        }

        SlabAdvisor advisor = new SlabAdvisor();
        int remaining = advisor.unitsToNextSlab(cycleUnits, slabs);
        if (remaining > 0) {
            tvSlabWarning.setText("Slab warning: " + remaining
                    + " more units reach the next slab. The higher rate applies to all your units.");
        } else {
            tvSlabWarning.setText("You are in the highest configured slab. Focus on reducing usage.");
        }

        int streak = calculateSavingStreak(cycleReadings, dailyAvg);
        if (streak == 0) {
            tvStreakBox.setVisibility(View.GONE);
        } else {
            tvStreakBox.setVisibility(View.VISIBLE);
            tvStreak.setText(streak + (streak == 1 ? " Day Saving Streak 🔥" : " Days Saving Streak 🔥"));
        }

        tvCycleProgress.setText(String.format(Locale.US,
                "Cycle: %d of %d days • %.0f kWh used", daysElapsed, totalCycleDays, cycleUnits));
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.US);
        }
        return name.length() > 0 ? ("" + name.charAt(0)).toUpperCase(Locale.US) : "?";
    }

    private int calculateSavingStreak(List<MeterReading> cycleReadings, double dailyAvg) {
        if (cycleReadings == null || cycleReadings.isEmpty() || dailyAvg <= 0) {
            return 0;
        }
        int streak = 0;
        for (int i = cycleReadings.size() - 1; i >= 0; i--) {
            double units = cycleReadings.get(i).getUnitsSinceLast();
            if (units <= dailyAvg) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }
}