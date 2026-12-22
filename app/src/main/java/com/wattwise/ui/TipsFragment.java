package com.wattwise.ui;

import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.wattwise.R;
import com.wattwise.data.ApplianceRepository;
import com.wattwise.data.ReadingRepository;
import com.wattwise.data.SettingsRepository;
import com.wattwise.logic.BillCalculator;
import com.wattwise.logic.ForecastEngine;
import com.wattwise.logic.TipsProvider;
import com.wattwise.model.Appliance;
import com.wattwise.model.BillSummary;
import com.wattwise.model.ChargeConfig;
import com.wattwise.model.MeterReading;
import com.wattwise.model.Tariff;
import com.wattwise.util.Constants;
import com.wattwise.util.CycleHelper;

import java.util.List;
import java.util.Locale;

/**
 * Tips screen: personalised tips (slab distance, top appliance, budget warning)
 * and dynamic general tips. Cards feature colored left borders and icons.
 */
public class TipsFragment extends Fragment {

    private LinearLayout personalTipsContainer;
    private LinearLayout generalTipsContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tips, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        personalTipsContainer = view.findViewById(R.id.personalTipsContainer);
        generalTipsContainer = view.findViewById(R.id.generalTipsContainer);

        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        long userId = prefs.getLong(Constants.KEY_USER_ID, -1);
        if (userId == -1) return;

        SettingsRepository settingsRepository = new SettingsRepository(requireContext());
        ReadingRepository readingRepository = new ReadingRepository(requireContext());
        ApplianceRepository applianceRepository = new ApplianceRepository(requireContext());

        int billingDay = settingsRepository.getBillingDay(userId);
        List<Tariff> slabs = settingsRepository.getSlabs(userId);
        ChargeConfig config = settingsRepository.getChargeConfig(userId);
        double load = settingsRepository.getSanctionedLoad(userId);
        double budget = settingsRepository.getMonthlyBudget(userId);

        List<MeterReading> readings = readingRepository.findByDateRange(
                userId, CycleHelper.cycleStartIso(billingDay), CycleHelper.todayIso());
        double cycleUnits = 0;
        for (MeterReading r : readings) {
            cycleUnits += r.getUnitsSinceLast();
        }

        int daysElapsed = CycleHelper.daysElapsedInCycle(billingDay);
        int totalCycleDays = CycleHelper.cycleDays(billingDay);

        // Forecast bill to compare against budget
        ForecastEngine forecastEngine = new ForecastEngine();
        BillSummary forecastBill = forecastEngine.forecastBill(
                cycleUnits, daysElapsed, totalCycleDays, load, 0, slabs, config);

        List<Appliance> appliances = applianceRepository.findAll(userId);
        double applianceTotal = 0;
        for (Appliance a : appliances) {
            applianceTotal += a.getMonthlyKwh();
        }

        TipsProvider tipsProvider = new TipsProvider();

        // 1. Slab distance tip
        String slabTip = tipsProvider.slabTip(cycleUnits, cycleUnits, slabs);
        addTipCard(personalTipsContainer, "⚠", slabTip, R.color.amber_warning);

        // 2. Top appliance tip
        String applianceTip = tipsProvider.topApplianceTip(appliances, applianceTotal);
        addTipCard(personalTipsContainer, "🔌", applianceTip, R.color.blue_accent);

        // 3. Real budget warning tip (only if forecast exceeds budget)
        if (forecastBill.getPayableAmount() > budget && budget > 0) {
            String budgetTip = String.format(Locale.US,
                    "Your forecasted bill (Rs %,.0f) is above your budget (Rs %,.0f). "
                            + "Reducing usage can help you stay within budget.",
                    forecastBill.getPayableAmount(), budget);
            addTipCard(personalTipsContainer, "💰", budgetTip, R.color.red_danger);
        }

        // General tips with icons
        for (String tip : tipsProvider.generalTips(appliances)) {
            String icon = pickIconForTip(tip);
            addTipCard(generalTipsContainer, icon, tip, R.color.green_success);
        }
    }

    private String pickIconForTip(String tip) {
        String lower = tip.toLowerCase(Locale.US);
        if (lower.contains("ac") || lower.contains("temperature")) return "❄";
        if (lower.contains("filter")) return "🧹";
        if (lower.contains("timer") || lower.contains("sleep")) return "⏰";
        if (lower.contains("led") || lower.contains("light")) return "💡";
        if (lower.contains("fan")) return "🌀";
        if (lower.contains("refrigerator") || lower.contains("fridge")) return "🧊";
        if (lower.contains("tv")) return "📺";
        return "💡";
    }

    private void addTipCard(LinearLayout container, String icon, String text, int accentColorRes) {
        int accentColor = requireContext().getColor(accentColorRes);

        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPadding(0, 0, 0, 0);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(resolveThemeColor(com.google.android.material.R.attr.colorSurface));
        bg.setCornerRadius(24f);
        bg.setStroke(2, accentColor);
        card.setBackground(bg);

        // Left accent bar
        View bar = new View(requireContext());
        bar.setLayoutParams(new LinearLayout.LayoutParams(8, LinearLayout.LayoutParams.MATCH_PARENT));
        bar.setBackgroundColor(accentColor);
        card.addView(bar);

        // Icon
        TextView tvIcon = new TextView(requireContext());
        tvIcon.setText(icon);
        tvIcon.setTextSize(18);
        tvIcon.setPadding(16, 16, 8, 16);
        card.addView(tvIcon);

        // Text
        TextView tv = new TextView(requireContext());
        tv.setText(text);
        tv.setTextColor(resolveThemeColor(android.R.attr.textColorPrimary));
        tv.setTextSize(13);
        tv.setPadding(0, 16, 16, 16);
        tv.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        card.addView(tv);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 14);
        card.setLayoutParams(lp);

        container.addView(card);
    }

    private int resolveThemeColor(int attr) {
        android.util.TypedValue tv = new android.util.TypedValue();
        requireContext().getTheme().resolveAttribute(attr, tv, true);
        return tv.data;
    }
}