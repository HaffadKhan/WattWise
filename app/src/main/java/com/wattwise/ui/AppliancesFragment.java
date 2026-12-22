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
import android.widget.ProgressBar;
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
 * Appliances screen: shows appliances as 2-column cards with monthly kWh,
 * real percentage share, and supports adding, editing, and deleting appliances.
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
        }

        // Build 2-column grid rows manually
        LinearLayout currentRow = null;
        for (int i = 0; i < appliances.size(); i++) {
            if (i % 2 == 0) {
                currentRow = new LinearLayout(requireContext());
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                currentRow.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
                appliancesContainer.addView(currentRow);
            }

            Appliance a = appliances.get(i);
            double share = applianceTotal > 0 ? (a.getMonthlyKwh() / applianceTotal) * 100.0 : 0;

            View card = createApplianceCard(a, share);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 2 == 0) {
                lp.setMargins(0, 0, 6, 10);
            } else {
                lp.setMargins(6, 0, 0, 10);
            }
            card.setLayoutParams(lp);
            currentRow.addView(card);
        }

        // Meter comparison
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

    private View createApplianceCard(Appliance a, double sharePct) {
        com.google.android.material.card.MaterialCardView card =
                new com.google.android.material.card.MaterialCardView(requireContext());
        card.setCardBackgroundColor(resolveThemeColor(com.google.android.material.R.attr.colorSurface));
        card.setRadius(12f);
        card.setCardElevation(0f);
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout inner = new LinearLayout(requireContext());
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(12, 12, 12, 12);

        // Top row: icon + name
        LinearLayout topRow = new LinearLayout(requireContext());
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

        android.widget.ImageView icon = new android.widget.ImageView(requireContext());
        icon.setLayoutParams(new LinearLayout.LayoutParams(22, 22));
        icon.setImageResource(R.drawable.ic_appliance);
        icon.setColorFilter(requireContext().getColor(R.color.blue_accent));
        topRow.addView(icon);

        TextView tvName = new TextView(requireContext());
        tvName.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvName.setPadding(8, 0, 0, 0);
        String qty = a.getQuantity() > 1 ? " × " + a.getQuantity() : "";
        tvName.setText(a.getName() + qty);
        tvName.setTextColor(resolveThemeColor(android.R.attr.textColorPrimary));
        tvName.setTextSize(14);
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);
        topRow.addView(tvName);

        inner.addView(topRow);

        // Formula
        TextView tvFormula = new TextView(requireContext());
        tvFormula.setText(String.format(Locale.US, "%.0f W × %.0f h × %d d",
                a.getWatts(), a.getHoursPerDay(), a.getDaysPerMonth()));
        tvFormula.setTextColor(resolveThemeColor(android.R.attr.textColorSecondary));
        tvFormula.setTextSize(11);
        tvFormula.setPadding(0, 4, 0, 0);
        inner.addView(tvFormula);

        // kWh
        TextView tvKwh = new TextView(requireContext());
        tvKwh.setText(String.format(Locale.US, "%.0f kWh", a.getMonthlyKwh()));
        tvKwh.setTextColor(resolveThemeColor(android.R.attr.textColorPrimary));
        tvKwh.setTextSize(16);
        tvKwh.setTypeface(null, android.graphics.Typeface.BOLD);
        tvKwh.setPadding(0, 6, 0, 0);
        inner.addView(tvKwh);

        // Progress bar + percentage
        LinearLayout shareRow = new LinearLayout(requireContext());
        shareRow.setOrientation(LinearLayout.HORIZONTAL);
        shareRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        shareRow.setPadding(0, 6, 0, 0);

        ProgressBar pb = new ProgressBar(requireContext(), null, android.R.attr.progressBarStyleHorizontal);
        pb.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        pb.setMax(100);
        pb.setProgress((int) Math.round(sharePct));
        shareRow.addView(pb);

        TextView tvShare = new TextView(requireContext());
        tvShare.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvShare.setPadding(6, 0, 0, 0);
        tvShare.setText(String.format(Locale.US, "%.0f%%", sharePct));
        tvShare.setTextColor(requireContext().getColor(R.color.green_success));
        tvShare.setTextSize(11);
        shareRow.addView(tvShare);

        inner.addView(shareRow);

        card.addView(inner);
        card.setOnClickListener(v -> showEditOrDeleteDialog(a));

        return card;
    }

    private int resolveThemeColor(int attr) {
        android.util.TypedValue tv = new android.util.TypedValue();
        requireContext().getTheme().resolveAttribute(attr, tv, true);
        return tv.data;
    }

    private void showAddDialog() {
        showApplianceDialog(null);
    }

    private void showEditOrDeleteDialog(Appliance appliance) {
        new AlertDialog.Builder(requireContext())
                .setTitle(appliance.getName())
                .setItems(new String[]{"Edit", "Delete"}, (dialog, which) -> {
                    if (which == 0) {
                        showApplianceDialog(appliance);
                    } else {
                        applianceRepository.delete(appliance.getId());
                        loadAppliances();
                        Toast.makeText(requireContext(), "Appliance deleted.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showApplianceDialog(@Nullable Appliance existing) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        EditText etName = new EditText(requireContext());
        etName.setHint("Name (e.g., Inverter AC)");
        if (existing != null) etName.setText(existing.getName());
        layout.addView(etName);

        EditText etWatts = new EditText(requireContext());
        etWatts.setHint("Watts (e.g., 900)");
        etWatts.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if (existing != null) etWatts.setText(String.valueOf(existing.getWatts()));
        layout.addView(etWatts);

        EditText etHours = new EditText(requireContext());
        etHours.setHint("Hours per day (e.g., 4)");
        etHours.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if (existing != null) etHours.setText(String.valueOf(existing.getHoursPerDay()));
        layout.addView(etHours);

        EditText etQty = new EditText(requireContext());
        etQty.setHint("Quantity (e.g., 1)");
        etQty.setInputType(InputType.TYPE_CLASS_NUMBER);
        if (existing != null) etQty.setText(String.valueOf(existing.getQuantity()));
        layout.addView(etQty);

        EditText etDays = new EditText(requireContext());
        etDays.setHint("Days per month (e.g., 30)");
        etDays.setInputType(InputType.TYPE_CLASS_NUMBER);
        if (existing != null) etDays.setText(String.valueOf(existing.getDaysPerMonth()));
        layout.addView(etDays);

        String title = existing == null ? "Add appliance" : "Edit appliance";
        String positive = existing == null ? "Add" : "Save";

        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setView(layout)
                .setPositiveButton(positive, (dialog, which) -> {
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

                        if (existing == null) {
                            applianceRepository.insert(new Appliance(0, userId, name, watts, hours, qty, days));
                        } else {
                            existing.setName(name);
                            existing.setWatts(watts);
                            existing.setHoursPerDay(hours);
                            existing.setQuantity(qty);
                            existing.setDaysPerMonth(days);
                            applianceRepository.update(existing);
                        }
                        loadAppliances();
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}