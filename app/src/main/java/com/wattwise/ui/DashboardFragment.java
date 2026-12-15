package com.wattwise.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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

import java.util.List;
import java.util.Locale;

/**
 * Dashboard screen wired to repositories and logic classes.
 */
public class DashboardFragment extends Fragment {

    private TextView tvUserName, tvEstimatedDate, tvEstimatedBill, tvBudget, tvForecast;
    private TextView tvUnitsUsed, tvToday, tvDailyAverage, tvVsLast;
    private TextView tvAlertBanner, tvSlabWarning;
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
        loadDashboardData();

        view.findViewById(R.id.tvSettingsLink).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new SettingsFragment())
                        .addToBackStack(null)
                        .commit());

        view.findViewById(R.id.cardAddReading).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                com.google.android.material.bottomnavigation.BottomNavigationView nav =
                        getActivity().findViewById(R.id.bottomNav);
                nav.setSelectedItemId(R.id.nav_add);
            }
        });
    }

    private void bindViews(View view) {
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
        budgetRing = view.findViewById(R.id.budgetRing);
    }

    private void loadDashboardData() {
        if (userId == -1) return;

        User user = userRepository.findById(userId);
        if (user != null) {
            tvUserName.setText(user.getName());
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
            tvSlabWarning.setText("ⓘ Slab warning: " + remaining
                    + " more units reach the next slab. The higher rate applies to all your units.");
        } else {
            tvSlabWarning.setText("ⓘ You are in the highest configured slab. Focus on reducing usage.");
        }
    }
}