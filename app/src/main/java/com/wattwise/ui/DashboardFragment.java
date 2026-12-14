package com.wattwise.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.wattwise.R;
import com.wattwise.data.UserRepository;
import com.wattwise.model.User;
import com.wattwise.util.Constants;

/**
 * Dashboard screen. Currently shows sample values; will be wired to repositories next.
 */
public class DashboardFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvUserName = view.findViewById(R.id.tvUserName);
        BudgetRingView ring = view.findViewById(R.id.budgetRing);
        ring.setPercent(55f);

        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        long userId = prefs.getLong(Constants.KEY_USER_ID, -1);
        if (userId != -1) {
            UserRepository userRepo = new UserRepository(requireContext());
            User user = userRepo.findById(userId);
            if (user != null) {
                tvUserName.setText(user.getName());
            }
        }
    }
}