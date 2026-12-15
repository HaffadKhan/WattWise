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
import com.wattwise.data.ReadingRepository;
import com.wattwise.data.SettingsRepository;
import com.wattwise.logic.BillCalculator;
import com.wattwise.logic.ComparisonService;
import com.wattwise.model.BillSummary;
import com.wattwise.model.ChargeConfig;
import com.wattwise.model.MeterReading;
import com.wattwise.model.Tariff;
import com.wattwise.util.Constants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Reports screen: month selector, heatmap, comparison, and history.
 */
public class ReportsFragment extends Fragment {

    private TextView tvMonthLabel, tvReportUnits, tvReportBill, tvComparison, tvPrevMonth, tvNextMonth;
    private HeatmapView heatmapView;
    private LinearLayout historyContainer;

    private ReadingRepository readingRepository;
    private SettingsRepository settingsRepository;
    private long userId;
    private Calendar currentMonth = Calendar.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reports, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        readingRepository = new ReadingRepository(requireContext());
        settingsRepository = new SettingsRepository(requireContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        userId = prefs.getLong(Constants.KEY_USER_ID, -1);

        tvMonthLabel = view.findViewById(R.id.tvMonthLabel);
        tvReportUnits = view.findViewById(R.id.tvReportUnits);
        tvReportBill = view.findViewById(R.id.tvReportBill);
        tvComparison = view.findViewById(R.id.tvComparison);
        tvPrevMonth = view.findViewById(R.id.tvPrevMonth);
        tvNextMonth = view.findViewById(R.id.tvNextMonth);
        heatmapView = view.findViewById(R.id.heatmapView);
        historyContainer = view.findViewById(R.id.historyContainer);

        tvPrevMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, -1);
            loadMonth();
        });
        tvNextMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, 1);
            loadMonth();
        });

        loadMonth();
    }

    private void loadMonth() {
        if (userId == -1) return;

        SimpleDateFormat monthFmt = new SimpleDateFormat("MMMM yyyy", Locale.US);
        tvMonthLabel.setText(monthFmt.format(currentMonth.getTime()));

        Calendar start = (Calendar) currentMonth.clone();
        start.set(Calendar.DAY_OF_MONTH, 1);
        Calendar end = (Calendar) currentMonth.clone();
        end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));

        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        List<MeterReading> readings = readingRepository.findByDateRange(
                userId, iso.format(start.getTime()), iso.format(end.getTime()));

        double monthUnits = 0;
        double[] dayUnits = new double[31];
        for (MeterReading r : readings) {
            monthUnits += r.getUnitsSinceLast();
            try {
                Calendar rd = Calendar.getInstance();
                rd.setTime(iso.parse(r.getDate()));
                int day = rd.get(Calendar.DAY_OF_MONTH);
                if (day >= 1 && day <= 31) {
                    dayUnits[day - 1] += r.getUnitsSinceLast();
                }
            } catch (Exception ignored) {
            }
        }

        List<Tariff> slabs = settingsRepository.getSlabs(userId);
        ChargeConfig config = settingsRepository.getChargeConfig(userId);
        double load = settingsRepository.getSanctionedLoad(userId);

        BillCalculator calculator = new BillCalculator();
        BillSummary bill = calculator.calculate(monthUnits, load, 0, slabs, config);

        tvReportUnits.setText(String.format(Locale.US, "%.0f kWh", monthUnits));
        tvReportBill.setText(String.format(Locale.US, "Rs %,.0f", bill.getPayableAmount()));

        List<Double> heatData = new ArrayList<>();
        for (double d : dayUnits) {
            heatData.add(d);
        }
        heatmapView.setData(heatData);

        // Compare with previous month
        Calendar prevStart = (Calendar) currentMonth.clone();
        prevStart.add(Calendar.MONTH, -1);
        prevStart.set(Calendar.DAY_OF_MONTH, 1);
        Calendar prevEnd = (Calendar) prevStart.clone();
        prevEnd.set(Calendar.DAY_OF_MONTH, prevEnd.getActualMaximum(Calendar.DAY_OF_MONTH));

        List<MeterReading> prevReadings = readingRepository.findByDateRange(
                userId, iso.format(prevStart.getTime()), iso.format(prevEnd.getTime()));
        double prevUnits = 0;
        for (MeterReading r : prevReadings) {
            prevUnits += r.getUnitsSinceLast();
        }

        ComparisonService comparisonService = new ComparisonService();
        double diffPct = comparisonService.percentDifference(monthUnits, prevUnits);
        tvComparison.setText(String.format(Locale.US,
                "Compared with last month: %+.1f%% (%.0f vs %.0f kWh)",
                diffPct, monthUnits, prevUnits));

        // History: list of months with readings
        historyContainer.removeAllViews();
        // Show current and previous 2 months
        for (int i = 0; i < 3; i++) {
            Calendar m = (Calendar) currentMonth.clone();
            m.add(Calendar.MONTH, -i);
            Calendar ms = (Calendar) m.clone();
            ms.set(Calendar.DAY_OF_MONTH, 1);
            Calendar me = (Calendar) m.clone();
            me.set(Calendar.DAY_OF_MONTH, me.getActualMaximum(Calendar.DAY_OF_MONTH));

            List<MeterReading> mReadings = readingRepository.findByDateRange(
                    userId, iso.format(ms.getTime()), iso.format(me.getTime()));
            double mUnits = 0;
            for (MeterReading r : mReadings) {
                mUnits += r.getUnitsSinceLast();
            }
            if (mUnits > 0) {
                BillSummary mb = calculator.calculate(mUnits, load, 0, slabs, config);
                TextView tv = new TextView(requireContext());
                tv.setText(String.format(Locale.US, "%s    %.0f kWh    Rs %,.0f",
                        new SimpleDateFormat("MMM yyyy", Locale.US).format(m.getTime()),
                        mUnits, mb.getPayableAmount()));
                tv.setPadding(0, 12, 0, 12);
                tv.setTextColor(requireContext().getColor(android.R.color.white));
                historyContainer.addView(tv);
            }
        }
    }
}