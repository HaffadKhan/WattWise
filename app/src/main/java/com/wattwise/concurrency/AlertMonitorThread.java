package com.wattwise.concurrency;

import android.content.Context;

import com.wattwise.data.ReadingRepository;
import com.wattwise.data.SettingsRepository;
import com.wattwise.logic.ForecastEngine;
import com.wattwise.logic.SlabAdvisor;
import com.wattwise.model.MeterReading;
import com.wattwise.model.Tariff;
import com.wattwise.util.Constants;
import com.wattwise.util.CycleHelper;
import com.wattwise.util.NotificationHelper;

import java.util.List;

/**
 * Background thread that monitors new readings and raises alerts.
 * Demonstrates Thread start(), sleep(), and a volatile stop flag.
 */
public class AlertMonitorThread extends Thread {

    private final Context context;
    private final ReadingQueue readingQueue;
    private final long userId;

    // Volatile ensures visibility across threads when stopping
    private volatile boolean running = true;

    public AlertMonitorThread(Context context, ReadingQueue readingQueue, long userId) {
        this.context = context.getApplicationContext();
        this.readingQueue = readingQueue;
        this.userId = userId;
    }

    @Override
    public void run() {
        while (running) {
            try {
                MeterReading reading = readingQueue.take();
                checkAlerts(reading);
            } catch (InterruptedException e) {
                // Restore interrupt status and exit loop
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                // Fault tolerance: keep thread alive even if one check fails
            }

            // Polling interval sleep
            try {
                Thread.sleep(Constants.ALERT_POLL_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Stops the thread gracefully.
     */
    public void stopMonitoring() {
        running = false;
        interrupt();
    }

    private void checkAlerts(MeterReading reading) {
        SettingsRepository settingsRepo = new SettingsRepository(context);
        ReadingRepository readingRepo = new ReadingRepository(context);

        int billingDay = settingsRepo.getBillingDay(userId);
        double alertThreshold = settingsRepo.getAlertThresholdPct(userId);
        List<Tariff> slabs = settingsRepo.getSlabs(userId);

        List<MeterReading> cycleReadings = readingRepo.findByDateRange(
                userId, CycleHelper.cycleStartIso(billingDay), CycleHelper.todayIso());

        double cycleUnits = 0;
        for (MeterReading r : cycleReadings) {
            cycleUnits += r.getUnitsSinceLast();
        }

        int daysElapsed = CycleHelper.daysElapsedInCycle(billingDay);
        ForecastEngine engine = new ForecastEngine();
        double dailyAvg = engine.dailyAverage(cycleUnits, daysElapsed);

        // High usage alert
        if (dailyAvg > 0 && reading.getUnitsSinceLast() > dailyAvg * (1 + alertThreshold / 100.0)) {
            double overPct = ((reading.getUnitsSinceLast() - dailyAvg) / dailyAvg) * 100.0;
            String message = String.format(
                    "High usage alert: today's usage is %.0f%% above your daily average.", overPct);
            NotificationHelper.showHighUsageNotification(context, message);
        }

        // Slab warning
        SlabAdvisor advisor = new SlabAdvisor();
        int remaining = advisor.unitsToNextSlab(cycleUnits, slabs);
        if (remaining > 0 && remaining <= 10) {
            NotificationHelper.showSlabWarningNotification(context,
                    "Only " + remaining + " units left before the next slab rate applies.");
        }
    }
}