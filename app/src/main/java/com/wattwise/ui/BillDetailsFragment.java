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
import com.wattwise.data.ReadingRepository;
import com.wattwise.data.SettingsRepository;
import com.wattwise.logic.BillCalculator;
import com.wattwise.model.BillSummary;
import com.wattwise.model.ChargeConfig;
import com.wattwise.model.MeterReading;
import com.wattwise.model.Tariff;
import com.wattwise.util.Constants;
import com.wattwise.util.CycleHelper;

import java.util.List;
import java.util.Locale;

/**
 * Bill details screen wired to BillCalculator.
 * Shows the real K-Electric-style breakdown for the current cycle.
 */
public class BillDetailsFragment extends Fragment {

    private TextView tvEstimateFor, tvBillRows, tvTotal, tvLateFee;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bill_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvEstimateFor = view.findViewById(R.id.tvEstimateFor);
        tvBillRows = view.findViewById(R.id.tvBillRows);
        tvTotal = view.findViewById(R.id.tvTotal);
        tvLateFee = view.findViewById(R.id.tvLateFee);

        loadBillDetails();
    }

    private void loadBillDetails() {
        SharedPreferences prefs = requireActivity().getSharedPreferences(Constants.PREF_NAME, 0);
        long userId = prefs.getLong(Constants.KEY_USER_ID, -1);
        if (userId == -1) return;

        SettingsRepository settingsRepository = new SettingsRepository(requireContext());
        ReadingRepository readingRepository = new ReadingRepository(requireContext());

        int billingDay = settingsRepository.getBillingDay(userId);
        double load = settingsRepository.getSanctionedLoad(userId);
        List<Tariff> slabs = settingsRepository.getSlabs(userId);
        ChargeConfig config = settingsRepository.getChargeConfig(userId);

        String startIso = CycleHelper.cycleStartIso(billingDay);
        String endIso = CycleHelper.todayIso();
        List<MeterReading> cycleReadings = readingRepository.findByDateRange(userId, startIso, endIso);

        double cycleUnits = 0;
        for (MeterReading r : cycleReadings) {
            cycleUnits += r.getUnitsSinceLast();
        }

        BillCalculator calculator = new BillCalculator();
        double slabRate = calculator.findSlabRate(cycleUnits, slabs);
        BillSummary bill = calculator.calculate(cycleUnits, load, 0, slabs, config);

        tvEstimateFor.setText(String.format(Locale.US, "Estimate for %.0f units", cycleUnits));

        String rows = String.format(Locale.US,
                "Fixed (%.1f kW)%22s\n" +
                        "Energy %.0f × %.2f%18s\n" +
                        "Quarterly adj.%20s\n" +
                        "FCA (%s)%22s\n" +
                        "PHL surcharge%20s\n" +
                        "Charges%28s\n" +
                        "Duty (%.1f%%)%23s\n" +
                        "Sales tax (%.0f%%)%20s\n" +
                        "MUCT (KMC)%22s",
                load, formatMoney(bill.getFixedCharges()),
                cycleUnits, slabRate, formatMoney(bill.getEnergyCharges()),
                formatMoney(bill.getUqaCharges()),
                config.getFcaMonth(), formatMoney(bill.getFcaCharges()),
                formatMoney(bill.getPhlCharges()),
                formatMoney(bill.getElectricityCharges()),
                config.getDutyPct(), formatMoney(bill.getDuty()),
                config.getSalesTaxPct(), formatMoney(bill.getSalesTax()),
                formatMoney(bill.getMuct())
        );

        tvBillRows.setText(rows);
        tvTotal.setText(String.format(Locale.US, "Total    Rs %,.2f", bill.getTotal()));
        tvLateFee.setText(String.format(Locale.US, "Late fee 5%%: Rs %,.2f", bill.getLateFeeFivePercent()));
    }

    private String formatMoney(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }
}