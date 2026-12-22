package com.wattwise.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.wattwise.R;
import com.wattwise.data.ApplianceRepository;
import com.wattwise.data.ReadingRepository;
import com.wattwise.data.SettingsRepository;
import com.wattwise.data.UserRepository;
import com.wattwise.logic.BillCalculator;
import com.wattwise.logic.ComparisonService;
import com.wattwise.logic.TipsProvider;
import com.wattwise.model.Appliance;
import com.wattwise.model.BillSummary;
import com.wattwise.model.ChargeConfig;
import com.wattwise.model.MeterReading;
import com.wattwise.model.Tariff;
import com.wattwise.model.User;
import com.wattwise.util.Constants;
import com.wattwise.util.PdfReportGenerator;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Reports screen: month selector, heatmap, comparison, history, and PDF download.
 */
public class ReportsFragment extends Fragment {

    private TextView tvMonthLabel, tvReportUnits, tvReportBill, tvComparison, tvPrevMonth, tvNextMonth;
    private HeatmapView heatmapView;
    private LinearLayout historyContainer;
    private Button btnExportPdf;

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
        btnExportPdf = view.findViewById(R.id.btnExportPdf);

        tvPrevMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, -1);
            loadMonth();
        });
        tvNextMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, 1);
            loadMonth();
        });

        btnExportPdf.setOnClickListener(v -> exportPdf());

        loadMonth();
    }

    private int resolveThemeColor(int attr) {
        TypedValue tv = new TypedValue();
        requireContext().getTheme().resolveAttribute(attr, tv, true);
        return tv.data;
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

        // History box
        historyContainer.removeAllViews();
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

                LinearLayout row = new LinearLayout(requireContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(8, 10, 8, 10);

                TextView tvMonth = new TextView(requireContext());
                tvMonth.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f));
                tvMonth.setText(new SimpleDateFormat("MMM yyyy", Locale.US).format(m.getTime()));
                tvMonth.setTextColor(resolveThemeColor(android.R.attr.textColorPrimary));
                tvMonth.setTextSize(13);
                row.addView(tvMonth);

                TextView tvUnits = new TextView(requireContext());
                tvUnits.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                tvUnits.setText(String.format(Locale.US, "%.0f kWh", mUnits));
                tvUnits.setTextColor(resolveThemeColor(android.R.attr.textColorPrimary));
                tvUnits.setTextSize(13);
                row.addView(tvUnits);

                TextView tvBill = new TextView(requireContext());
                tvBill.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                tvBill.setGravity(android.view.Gravity.END);
                tvBill.setText(String.format(Locale.US, "Rs %,.0f", mb.getPayableAmount()));
                tvBill.setTextColor(requireContext().getColor(R.color.blue_accent));
                tvBill.setTextSize(13);
                tvBill.setTypeface(null, android.graphics.Typeface.BOLD);
                row.addView(tvBill);

                historyContainer.addView(row);

                View divider = new View(requireContext());
                divider.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1));
                divider.setBackgroundColor(0x22888888);
                historyContainer.addView(divider);
            }
        }
    }

    private void exportPdf() {
        if (userId == -1) return;

        ApplianceRepository applianceRepository = new ApplianceRepository(requireContext());

        SimpleDateFormat monthFmt = new SimpleDateFormat("MMMM yyyy", Locale.US);
        String monthLabel = monthFmt.format(currentMonth.getTime());

        Calendar start = (Calendar) currentMonth.clone();
        start.set(Calendar.DAY_OF_MONTH, 1);
        Calendar end = (Calendar) currentMonth.clone();
        end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        List<MeterReading> readings = readingRepository.findByDateRange(
                userId, iso.format(start.getTime()), iso.format(end.getTime()));

        double monthUnits = 0;
        for (MeterReading r : readings) {
            monthUnits += r.getUnitsSinceLast();
        }

        List<Tariff> slabs = settingsRepository.getSlabs(userId);
        ChargeConfig config = settingsRepository.getChargeConfig(userId);
        double load = settingsRepository.getSanctionedLoad(userId);
        BillSummary bill = new BillCalculator().calculate(monthUnits, load, 0, slabs, config);

        List<Appliance> appliances = applianceRepository.findAll(userId);

        UserRepository userRepo = new UserRepository(requireContext());
        User user = userRepo.findById(userId);
        String userName = user != null ? user.getName() : "User";
        String city = settingsRepository.getCity(userId);
        String meterNo = settingsRepository.getMeterNo(userId);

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

        List<String> tips = new TipsProvider().generalTips(appliances);

        try {
            PdfReportGenerator generator = new PdfReportGenerator();
            File pdfFile = generator.generate(
                    requireContext(), userName, city, meterNo, monthLabel,
                    monthUnits, bill, prevUnits, readings, appliances, tips);

            String displayName = "WattWise_report_" + monthLabel.replace(" ", "_") + ".pdf";
            generator.saveToDownloads(requireContext(), pdfFile, displayName);

            android.widget.Toast.makeText(requireContext(),
                    "PDF saved to Downloads: " + displayName,
                    android.widget.Toast.LENGTH_LONG).show();

            android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
                    requireContext(), "com.wattwise.fileprovider", pdfFile);
            android.content.Intent shareIntent = new android.content.Intent(
                    android.content.Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(android.content.Intent.EXTRA_STREAM, uri);
            shareIntent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(android.content.Intent.createChooser(shareIntent, "Open or share report"));

        } catch (Exception e) {
            android.widget.Toast.makeText(requireContext(),
                    "Failed to generate PDF: " + e.getMessage(),
                    android.widget.Toast.LENGTH_LONG).show();
        }
    }
}