package com.wattwise.ui;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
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
import com.wattwise.data.ApplianceRepository;
import com.wattwise.data.ReadingRepository;
import com.wattwise.data.SettingsRepository;
import com.wattwise.model.Appliance;
import com.wattwise.model.MeterReading;
import com.wattwise.util.Constants;
import com.wattwise.util.CycleHelper;

import java.util.List;
import java.util.Locale;

/**
 * Appliances screen: shows appliances with monthly kWh and comparison to meter units.
 */
public class AppliancesFragment extends Fragment {

    private LinearLayout appliancesContainer;
    private TextView tvComparisonBox;
    private Button btnAddAppliance;

    private ApplianceRepository applianceRepository;
    private ReadingRepository readingRepository;
    private SettingsRepository settingsRepository;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_appliances, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        applianceRepository = new ApplianceRepository(requireContext());
        readingRepository = new ReadingRepository(requireContext());
        settingsRepository = new SettingsRepository(requireContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        userId = prefs.getLong(Constants.KEY_USER_ID, -1);

        appliancesContainer = view.findViewById(R.id.appliancesContainer);
        tvComparisonBox = view.findViewById(R.id.tvComparisonBox);
        btnAddAppliance = view.findViewById(R.id.btnAddAppliance);

        if (userId != -1) {
            applianceRepository.seedSampleAppliances(userId);
        }

        loadAppliances();

        btnAddAppliance.setOnClickListener(v -> showAddDialog());
    }

    private void loadAppliances() {
        appliancesContainer.removeAllViews();
        List<Appliance> appliances = applianceRepository.findAll(userId);

        double applianceTotal = 0;
        for (Appliance a : appliances) {
            applianceTotal += a.getMonthlyKwh();
            addApplianceRow(a);
        }

        // Meter units for current cycle
        int billingDay = settingsRepository.getBillingDay(userId);
        List<MeterReading> readings = readingRepository.findByDateRange(
                userId, CycleHelper.cycleStartIso(billingDay), CycleHelper.todayIso());
        double meterUnits = 0;
        for (MeterReading r : readings) {
            meterUnits += r.getUnitsSinceLast();
        }

        String comparisonText;
        if (meterUnits > 0) {
            double diffPct = Math.abs((applianceTotal - meterUnits) / meterUnits) * 100.0;
            String status = diffPct <= 5 ? "within 5%" : String.format(Locale.US, "%.0f%% off", diffPct);
            comparisonText = String.format(Locale.US,
                    "Appliances: %.0f kWh\nMeter: %.0f kWh (%s)", applianceTotal, meterUnits, status);
        } else {
            comparisonText = String.format(Locale.US,
                    "Appliances: %.0f kWh\nMeter: — (add readings to compare)", applianceTotal);
        }
        tvComparisonBox.setText(comparisonText);
    }

    private void addApplianceRow(Appliance a) {
        View row = LayoutInflater.from(requireContext())
                .inflate(android.R.layout.simple_list_item_2, appliancesContainer, false);
        TextView tv1 = row.findViewById(android.R.id.text1);
        TextView tv2 = row.findViewById(android.R.id.text2);

        String qty = a.getQuantity() > 1 ? " × " + a.getQuantity() : "";
        tv1.setText(a.getName() + qty);

        String formula = String.format(Locale.US, "%.0f W × %.0f h × %d d",
                a.getWatts(), a.getHoursPerDay(), a.getDaysPerMonth());
        tv2.setText(formula);

        TextView tvKwh = new TextView(requireContext());
        tvKwh.setText(String.format(Locale.US, "%.0f kWh", a.getMonthlyKwh()));
        tvKwh.setTextColor(requireContext().getColor(android.R.color.white));
        tvKwh.setTextSize(14);
        tvKwh.setPadding(0, 0, 0, 12);

        LinearLayout wrapper = new LinearLayout(requireContext());
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(row);
        wrapper.addView(tvKwh);

        appliancesContainer.addView(wrapper);
    }

    private void showAddDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        EditText etName = new EditText(requireContext());
        etName.setHint("Name (e.g., Inverter AC)");
        layout.addView(etName);

        EditText etWatts = new EditText(requireContext());
        etWatts.setHint("Watts (e.g., 900)");
        etWatts.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etWatts);

        EditText etHours = new EditText(requireContext());
        etHours.setHint("Hours per day (e.g., 4)");
        etHours.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etHours);

        EditText etQty = new EditText(requireContext());
        etQty.setHint("Quantity (e.g., 1)");
        etQty.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(etQty);

        EditText etDays = new EditText(requireContext());
        etDays.setHint("Days per month (e.g., 30)");
        etDays.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(etDays);

        new AlertDialog.Builder(requireContext())
                .setTitle("Add appliance")
                .setView(layout)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Enter appliance name.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        double watts = Double.parseDouble(etWatts.getText().toString());
                        double hours = Double.parseDouble(etHours.getText().toString());
                        int qty = Integer.parseInt(etQty.getText().toString());
                        int days = Integer.parseInt(etDays.getText().toString());

                        applianceRepository.insert(new Appliance(0, userId, name, watts, hours, qty, days));
                        loadAppliances();
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}