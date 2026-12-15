package com.wattwise.ui;

import android.app.AlertDialog;
import android.content.Intent;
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

import com.wattwise.LabDemoActivity;
import com.wattwise.LoginActivity;
import com.wattwise.R;
import com.wattwise.data.SettingsRepository;
import com.wattwise.model.ChargeConfig;
import com.wattwise.model.Tariff;
import com.wattwise.util.Constants;

import java.util.List;
import java.util.Locale;

/**
 * Settings screen: shows tariff slabs and charges; allows editing budget/threshold,
 * opening profile, running lab demos, and logging out.
 */
public class SettingsFragment extends Fragment {

    private TextView tvSettingsInfo;
    private SettingsRepository settingsRepository;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        settingsRepository = new SettingsRepository(requireContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        userId = prefs.getLong(Constants.KEY_USER_ID, -1);

        tvSettingsInfo = view.findViewById(R.id.tvSettingsInfo);
        Button btnEditBudget = view.findViewById(R.id.btnEditBudget);
        Button btnProfile = view.findViewById(R.id.btnProfile);
        Button btnLabDemos = view.findViewById(R.id.btnLabDemos);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        loadSettingsInfo();

        btnEditBudget.setOnClickListener(v -> showEditBudgetDialog());

        btnProfile.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new ProfileFragment())
                        .addToBackStack(null)
                        .commit());

        btnLabDemos.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), LabDemoActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> logout());
    }

    private void loadSettingsInfo() {
        if (userId == -1) return;

        List<Tariff> slabs = settingsRepository.getSlabs(userId);
        ChargeConfig config = settingsRepository.getChargeConfig(userId);
        double budget = settingsRepository.getMonthlyBudget(userId);
        double threshold = settingsRepository.getAlertThresholdPct(userId);
        int billingDay = settingsRepository.getBillingDay(userId);

        StringBuilder sb = new StringBuilder();
        sb.append("Tariff slabs (Rs per unit)\n");
        for (Tariff s : slabs) {
            sb.append(String.format(Locale.US, "%d to %d    %.2f\n", s.getFromUnits(), s.getToUnits(), s.getRate()));
        }
        sb.append("\nOther charges\n");
        sb.append(String.format(Locale.US, "Fixed per kW    %.2f\n", config.getFixedPerKw()));
        sb.append(String.format(Locale.US, "Quarterly adj.    %.4f\n", config.getUqaRate()));
        sb.append(String.format(Locale.US, "FCA %s    %.4f\n", config.getFcaMonth(), config.getFcaRate()));
        sb.append(String.format(Locale.US, "PHL surcharge    %.2f\n", config.getPhlRate()));
        sb.append(String.format(Locale.US, "Duty / Sales tax    %.1f%% / %.0f%%\n", config.getDutyPct(), config.getSalesTaxPct()));
        sb.append(String.format(Locale.US, "MUCT    %.2f\n", config.getMuct()));
        sb.append("\nAlerts and budget\n");
        sb.append(String.format(Locale.US, "Alert above average    %.0f%%\n", threshold));
        sb.append(String.format(Locale.US, "Monthly budget    Rs %,.0f\n", budget));
        sb.append(String.format(Locale.US, "Cycle starts on day    %d\n", billingDay));

        tvSettingsInfo.setText(sb.toString());
    }

    private void showEditBudgetDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        EditText etBudget = new EditText(requireContext());
        etBudget.setHint("Monthly budget (Rs)");
        etBudget.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etBudget.setText(String.valueOf(settingsRepository.getMonthlyBudget(userId)));
        layout.addView(etBudget);

        EditText etThreshold = new EditText(requireContext());
        etThreshold.setHint("Alert threshold (%)");
        etThreshold.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etThreshold.setText(String.valueOf(settingsRepository.getAlertThresholdPct(userId)));
        layout.addView(etThreshold);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit budget and alert")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    try {
                        double budget = Double.parseDouble(etBudget.getText().toString());
                        double threshold = Double.parseDouble(etThreshold.getText().toString());
                        settingsRepository.saveProfile(userId,
                                settingsRepository.getConsumerNo(userId),
                                settingsRepository.getMeterNo(userId),
                                settingsRepository.getCity(userId),
                                settingsRepository.getTariffType(userId),
                                settingsRepository.getSanctionedLoad(userId),
                                settingsRepository.getBillingDay(userId),
                                budget, threshold);
                        loadSettingsInfo();
                        Toast.makeText(requireContext(), "Settings updated.", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logout() {
        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        prefs.edit().putBoolean(Constants.KEY_LOGGED_IN, false)
                .putLong(Constants.KEY_USER_ID, -1)
                .apply();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }
}