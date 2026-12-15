package com.wattwise.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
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
import com.wattwise.exception.InvalidReadingException;
import com.wattwise.logic.ReadingValidator;
import com.wattwise.model.MeterReading;
import com.wattwise.util.Constants;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Daily entry screen: allows the user to save a meter reading or undo the last one.
 * New readings are pushed to ReadingQueue for AlertMonitorThread to process.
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
    private ReadingValidator validator;
    private long userId;

    private ReadingQueue readingQueue;
    private AlertMonitorThread alertThread;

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

        String today = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
        etDate.setText(today);

        // Start the alert monitor thread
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

    private void updatePreviousAndRecent() {
        MeterReading latest = readingRepository.findLatest(userId);
        double previous = latest != null ? latest.getReading() : 0;
        tvPrevious.setText("Previous: " + (previous > 0 ? String.format(Locale.US, "%.0f", previous) : "—"));

        recentContainer.removeAllViews();
        List<MeterReading> all = readingRepository.findAll(userId);
        int limit = Math.min(3, all.size());
        for (int i = 0; i < limit; i++) {
            MeterReading r = all.get(i);
            TextView tv = new TextView(requireContext());
            tv.setText(r.getDate() + "    " + String.format(Locale.US, "%.0f (+%.0f)", r.getReading(), r.getUnitsSinceLast()));
            tv.setPadding(0, 12, 0, 12);
            tv.setTextColor(requireContext().getColor(android.R.color.white));
            recentContainer.addView(tv);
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

        MeterReading latest = readingRepository.findLatest(userId);
        double previous = latest != null ? latest.getReading() : 0;

        try {
            validator.validate(previous, newReading);
        } catch (InvalidReadingException e) {
            Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        double units = previous > 0 ? newReading - previous : newReading;
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        MeterReading reading = new MeterReading(0, userId, date, newReading, units);
        readingRepository.insert(reading);

        // Push to queue so AlertMonitorThread checks for high usage
        try {
            readingQueue.put(reading);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        tvCalculation.setText("Today: " + String.format(Locale.US, "%.0f", units) + " kWh");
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