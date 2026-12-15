package com.wattwise.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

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
 * Profile screen: shows user details and allows editing.
 */
public class ProfileFragment extends Fragment {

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
        long userId = prefs.getLong(Constants.KEY_USER_ID, -1);

        TextView tvInitials = view.findViewById(R.id.tvInitials);
        TextView tvName = view.findViewById(R.id.tvProfileName);
        TextView tvEmail = view.findViewById(R.id.tvProfileEmail);
        TextView tvInfo = view.findViewById(R.id.tvProfileInfo);
        Button btnEdit = view.findViewById(R.id.btnEditProfile);

        if (userId != -1) {
            UserRepository userRepo = new UserRepository(requireContext());
            SettingsRepository settingsRepo = new SettingsRepository(requireContext());
            ReadingRepository readingRepo = new ReadingRepository(requireContext());

            User user = userRepo.findById(userId);
            if (user != null) {
                tvName.setText(user.getName());
                tvEmail.setText(user.getEmail());
                String initials = getInitials(user.getName());
                tvInitials.setText(initials);
            }

            String consumerNo = settingsRepo.getConsumerNo(userId);
            String meterNo = settingsRepo.getMeterNo(userId);
            String city = settingsRepo.getCity(userId);
            String tariff = settingsRepo.getTariffType(userId);
            double load = settingsRepo.getSanctionedLoad(userId);
            MeterReading latest = readingRepo.findLatest(userId);
            String lastReading = latest != null ? latest.getDate() : "—";

            String info = String.format(Locale.US,
                    "Consumer no.    %s\nMeter no.    %s\nCity    %s\nTariff    %s\nSanctioned load    %.1f kW\nLast reading date    %s",
                    consumerNo.isEmpty() ? "—" : consumerNo,
                    meterNo.isEmpty() ? "—" : meterNo,
                    city, tariff, load, lastReading);
            tvInfo.setText(info);
        }

        btnEdit.setOnClickListener(v ->
                android.widget.Toast.makeText(requireContext(),
                        "Edit profile coming soon.", android.widget.Toast.LENGTH_SHORT).show());
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.US);
        }
        return name.length() > 0 ? ("" + name.charAt(0)).toUpperCase(Locale.US) : "?";
    }
}