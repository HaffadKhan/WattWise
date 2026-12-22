package com.wattwise.ui;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.wattwise.R;
import com.wattwise.concurrency.AlertMonitorThread;
import com.wattwise.concurrency.ReadingQueue;
import com.wattwise.data.ReadingRepository;
import com.wattwise.data.SettingsRepository;
import com.wattwise.exception.InvalidReadingException;
import com.wattwise.logic.ReadingValidator;
import com.wattwise.model.MeterReading;
import com.wattwise.util.Constants;
import com.wattwise.util.CycleHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Daily entry screen: allows the user to save a meter reading or undo the last one.
 * Supports date selection via DatePickerDialog and back-dated readings.
 * Shows real cycle total in the green calculation box.
 */
public class DailyEntryFragment extends Fragment {

    private EditText etDate;
    private EditText etMeterReading;
    private TextView tvPrevious;
    private TextView tvCalculation;
    private Button btnSaveReading;
    private TextView tvUndo;
    private LinearLayout recentContainer;

    private ReadingRepository readingRepository;
    private SettingsRepository settingsRepository;
    private ReadingValidator validator;
    private long userId;

    private ReadingQueue readingQueue;
    private AlertMonitorThread alertThread;

    private String selectedDateIso;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_daily_entry, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        readingRepository = new ReadingRepository(requireContext());
        settingsRepository = new SettingsRepository(requireContext());
        validator = new ReadingValidator();

        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        userId = prefs.getLong(Constants.KEY_USER_ID, -1);

        etDate = view.findViewById(R.id.etDate);
        etMeterReading = view.findViewById(R.id.etMeterReading);
        tvPrevious = view.findViewById(R.id.tvPrevious);
        tvCalculation = view.findViewById(R.id.tvCalculation);
        btnSaveReading = view.findViewById(R.id.btnSaveReading);
        tvUndo = view.findViewById(R.id.tvUndo);
        recentContainer = view.findViewById(R.id.recentContainer);

        Calendar today = Calendar.getInstance();
        setSelectedDate(today);

        View dateBox = view.findViewById(R.id.dateBox);
        dateBox.setOnClickListener(v -> showDatePicker());
        etDate.setOnClickListener(v -> showDatePicker());

        readingQueue = new ReadingQueue(10);
        alertThread = new AlertMonitorThread(requireContext(), readingQueue, userId);
        alertThread.start();

        updatePreviousAndRecent();

        btnSaveReading.setOnClickListener(v -> saveReading());
        tvUndo.setOnClickListener(v -> undoLastReading());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (alertThread != null) {
            alertThread.stopMonitoring();
        }
    }

    private void setSelectedDate(Calendar cal) {
        String display = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(cal.getTime());
        etDate.setText(display);
        selectedDateIso = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
        updatePreviousForSelectedDate();
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        if (selectedDateIso != null) {
            try {
                cal.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(selectedDateIso));
            } catch (Exception ignored) {
            }
        }
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog picker = new DatePickerDialog(requireContext(),
                (view, y, m, d) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(y, m, d);
                    setSelectedDate(chosen);
                }, year, month, day);
        picker.getDatePicker().setMaxDate(System.currentTimeMillis());
        picker.show();
    }

    private int resolveThemeColor(int attr) {
        TypedValue tv = new TypedValue();
        requireContext().getTheme().resolveAttribute(attr, tv, true);
        return tv.data;
    }

    private void updatePreviousForSelectedDate() {
        if (selectedDateIso == null) return;
        MeterReading previousReading = readingRepository.findLatestBefore(userId, selectedDateIso);
        double previous = previousReading != null ? previousReading.getReading() : 0;
        tvPrevious.setText("Previous: " + (previous > 0 ? String.format(Locale.US, "%.0f", previous) : "—"));
    }

    private void updateCalculationBox() {
        if (userId == -1) return;
        int billingDay = settingsRepository.getBillingDay(userId);
        List<MeterReading> cycleReadings = readingRepository.findByDateRange(
                userId, CycleHelper.cycleStartIso(billingDay), CycleHelper.todayIso());
        double cycleTotal = 0;
        for (MeterReading r : cycleReadings) {
            cycleTotal += r.getUnitsSinceLast();
        }
        MeterReading latest = readingRepository.findLatest(userId);
        double todayUnits = latest != null ? latest.getUnitsSinceLast() : 0;

        tvCalculation.setText(String.format(Locale.US,
                "Today: %.0f kWh\nCycle total: %.0f kWh", todayUnits, cycleTotal));
    }

    private void updatePreviousAndRecent() {
        updatePreviousForSelectedDate();
        updateCalculationBox();

        recentContainer.removeAllViews();
        List<MeterReading> all = readingRepository.findAll(userId);
        int limit = Math.min(5, all.size());
        int textPrimary = resolveThemeColor(android.R.attr.textColorPrimary);
        int green = requireContext().getColor(R.color.green_success);

        for (int i = 0; i < limit; i++) {
            MeterReading r = all.get(i);

            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(8, 10, 8, 10);

            TextView tvDate = new TextView(requireContext());
            tvDate.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f));
            tvDate.setText(r.getDate());
            tvDate.setTextColor(textPrimary);
            tvDate.setTextSize(12);
            row.addView(tvDate);

            TextView tvReading = new TextView(requireContext());
            tvReading.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tvReading.setText(String.format(Locale.US, "%.0f", r.getReading()));
            tvReading.setTextColor(textPrimary);
            tvReading.setTextSize(12);
            row.addView(tvReading);

            TextView tvUnits = new TextView(requireContext());
            tvUnits.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.8f));
            tvUnits.setGravity(Gravity.END);
            tvUnits.setText(String.format(Locale.US, "+%.0f", r.getUnitsSinceLast()));
            tvUnits.setTextColor(green);
            tvUnits.setTextSize(12);
            tvUnits.setTypeface(null, android.graphics.Typeface.BOLD);
            row.addView(tvUnits);

            View divider = new View(requireContext());
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
            divider.setBackgroundColor(0x22888888);

            recentContainer.addView(row);
            recentContainer.addView(divider);
        }
    }

    private void saveReading() {
        String readingText = etMeterReading.getText().toString().trim();
        if (readingText.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter a reading.", Toast.LENGTH_SHORT).show();
            return;
        }

        double newReading;
        try {
            newReading = Double.parseDouble(readingText);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Invalid number.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDateIso == null) {
            selectedDateIso = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        }

        MeterReading previousReading = readingRepository.findLatestBefore(userId, selectedDateIso);
        double previous = previousReading != null ? previousReading.getReading() : 0;

        try {
            validator.validate(previous, newReading);
        } catch (InvalidReadingException e) {
            Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        double units = previous > 0 ? newReading - previous : newReading;

        MeterReading reading = new MeterReading(0, userId, selectedDateIso, newReading, units);
        readingRepository.insert(reading);

        try {
            readingQueue.put(reading);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        etMeterReading.setText("");
        updatePreviousAndRecent();

        Toast.makeText(requireContext(), "Reading saved.", Toast.LENGTH_SHORT).show();
    }

    private void undoLastReading() {
        boolean deleted = readingRepository.deleteLatest(userId);
        if (deleted) {
            Toast.makeText(requireContext(), "Last reading undone.", Toast.LENGTH_SHORT).show();
            updatePreviousAndRecent();
        } else {
            Toast.makeText(requireContext(), "No reading to undo.", Toast.LENGTH_SHORT).show();
        }
    }
}