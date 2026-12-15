package com.wattwise.ui;

import android.content.SharedPreferences;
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
import com.wattwise.logic.TipsProvider;
import com.wattwise.model.Appliance;
import com.wattwise.model.MeterReading;
import com.wattwise.model.Tariff;
import com.wattwise.util.Constants;
import com.wattwise.util.CycleHelper;

import java.util.List;

/**
 * Tips screen: personalised tips (slab distance, top appliance) and general tips.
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
        List<MeterReading> readings = readingRepository.findByDateRange(
                userId, CycleHelper.cycleStartIso(billingDay), CycleHelper.todayIso());
        double cycleUnits = 0;
        for (MeterReading r : readings) {
            cycleUnits += r.getUnitsSinceLast();
        }

        List<Appliance> appliances = applianceRepository.findAll(userId);
        double applianceTotal = 0;
        for (Appliance a : appliances) {
            applianceTotal += a.getMonthlyKwh();
        }

        TipsProvider tipsProvider = new TipsProvider();

        // Personal tips
        String slabTip = tipsProvider.slabTip(cycleUnits, cycleUnits, slabs);
        addTipCard(personalTipsContainer, slabTip, "#1A2A3A", "#2196F3");

        String applianceTip = tipsProvider.topApplianceTip(appliances, applianceTotal);
        addTipCard(personalTipsContainer, applianceTip, "#3A2E10", "#EF9F27");

        // General tips
        for (String tip : tipsProvider.generalTips()) {
            addTipCard(generalTipsContainer, tip, "#1A3A1A", "#639922");
        }
    }

    private void addTipCard(LinearLayout container, String text, String bgColor, String textColor) {
        TextView tv = new TextView(requireContext());
        tv.setText(text);
        tv.setTextColor(android.graphics.Color.parseColor(textColor));
        tv.setBackgroundColor(android.graphics.Color.parseColor(bgColor));
        tv.setPadding(24, 24, 24, 24);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 16);
        tv.setLayoutParams(lp);
        container.addView(tv);
    }
}