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
import com.wattwise.data.ReadingRepository;
import com.wattwise.data.SettingsRepository;
import com.wattwise.data.UserRepository;
import com.wattwise.model.MeterReading;
import com.wattwise.model.User;
import com.wattwise.util.Constants;

import java.util.Locale;

/**
 * Profile screen: shows user details and allows editing profile information.
 */
public class ProfileFragment extends Fragment {

    private TextView tvInitials, tvName, tvEmail, tvInfo;
    private Button btnEdit;

    private UserRepository userRepository;
    private SettingsRepository settingsRepository;
    private ReadingRepository readingRepository;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        userId = prefs.getLong(Constants.KEY_USER_ID, -1);

        userRepository = new UserRepository(requireContext());
        settingsRepository = new SettingsRepository(requireContext());
        readingRepository = new ReadingRepository(requireContext());

        tvInitials = view.findViewById(R.id.tvInitials);
        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvInfo = view.findViewById(R.id.tvProfileInfo);
        btnEdit = view.findViewById(R.id.btnEditProfile);

        loadProfile();

        btnEdit.setOnClickListener(v -> showEditDialog());
    }

    private void loadProfile() {
        if (userId == -1) return;

        User user = userRepository.findById(userId);
        if (user != null) {
            tvName.setText(user.getName());
            tvEmail.setText(user.getEmail());
            tvInitials.setText(getInitials(user.getName()));
        }

        String consumerNo = settingsRepository.getConsumerNo(userId);
        String meterNo = settingsRepository.getMeterNo(userId);
        String city = settingsRepository.getCity(userId);
        String tariff = settingsRepository.getTariffType(userId);
        double load = settingsRepository.getSanctionedLoad(userId);
        MeterReading latest = readingRepository.findLatest(userId);
        String lastReading = latest != null ? latest.getDate() : "—";

        String info = String.format(Locale.US,
                "Consumer no.    %s\nMeter no.    %s\nCity    %s\nTariff    %s\nSanctioned load    %.1f kW\nLast reading date    %s",
                consumerNo.isEmpty() ? "—" : consumerNo,
                meterNo.isEmpty() ? "—" : meterNo,
                city, tariff, load, lastReading);
        tvInfo.setText(info);
    }

    private void showEditDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        EditText etConsumer = new EditText(requireContext());
        etConsumer.setHint("Consumer no.");
        etConsumer.setText(settingsRepository.getConsumerNo(userId));
        layout.addView(etConsumer);

        EditText etMeter = new EditText(requireContext());
        etMeter.setHint("Meter no.");
        etMeter.setText(settingsRepository.getMeterNo(userId));
        layout.addView(etMeter);

        EditText etCity = new EditText(requireContext());
        etCity.setHint("City");
        etCity.setText(settingsRepository.getCity(userId));
        layout.addView(etCity);

        EditText etTariff = new EditText(requireContext());
        etTariff.setHint("Tariff (e.g., A1-R)");
        etTariff.setText(settingsRepository.getTariffType(userId));
        layout.addView(etTariff);

        EditText etLoad = new EditText(requireContext());
        etLoad.setHint("Sanctioned load (kW)");
        etLoad.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etLoad.setText(String.valueOf(settingsRepository.getSanctionedLoad(userId)));
        layout.addView(etLoad);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit profile")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    try {
                        String consumer = etConsumer.getText().toString().trim();
                        String meter = etMeter.getText().toString().trim();
                        String city = etCity.getText().toString().trim();
                        String tariff = etTariff.getText().toString().trim();
                        double load = Double.parseDouble(etLoad.getText().toString());

                        // Preserve existing budget, threshold, and billing day
                        settingsRepository.saveProfile(userId,
                                consumer,
                                meter,
                                city.isEmpty() ? Constants.DEFAULT_CITY : city,
                                tariff.isEmpty() ? Constants.DEFAULT_TARIFF_TYPE : tariff,
                                load,
                                settingsRepository.getBillingDay(userId),
                                settingsRepository.getMonthlyBudget(userId),
                                settingsRepository.getAlertThresholdPct(userId));

                        loadProfile();
                        Toast.makeText(requireContext(), "Profile updated.", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.US);
        }
        return name.length() > 0 ? ("" + name.charAt(0)).toUpperCase(Locale.US) : "?";
    }
}