package com.wattwise;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.wattwise.concurrency.DeadlockDemo;
import com.wattwise.logic.SlabAdvisor;
import com.wattwise.model.Tariff;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Lab Demo screen for viva: runs thread, deadlock, and immutability demos with live logs.
 */
public class LabDemoActivity extends AppCompatActivity {

    private TextView tvLogOutput;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_demo);

        tvLogOutput = findViewById(R.id.tvLogOutput);
        Button btnThreadDemo = findViewById(R.id.btnThreadDemo);
        Button btnDeadlockDemo = findViewById(R.id.btnDeadlockDemo);
        Button btnDeadlockFix = findViewById(R.id.btnDeadlockFix);
        Button btnImmutabilityDemo = findViewById(R.id.btnImmutabilityDemo);

        btnThreadDemo.setOnClickListener(v -> runThreadDemo());
        btnDeadlockDemo.setOnClickListener(v -> runDeadlockDemo());
        btnDeadlockFix.setOnClickListener(v -> runDeadlockFix());
        btnImmutabilityDemo.setOnClickListener(v -> runImmutabilityDemo());
    }

    private void log(String message) {
        String time = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        mainHandler.post(() -> tvLogOutput.append("[" + time + "] " + message + "\n"));
    }

    private void runThreadDemo() {
        tvLogOutput.setText("");
        log("Thread demo started");
        Thread thread = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                log("Worker thread step " + i);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            log("Worker thread finished");
        });
        thread.start();
    }

    private void runDeadlockDemo() {
        tvLogOutput.setText("");
        log("Deadlock demo started (both threads will block)");
        DeadlockDemo demo = new DeadlockDemo();
        demo.runDeadlockScenario(this::log);
    }

    private void runDeadlockFix() {
        tvLogOutput.setText("");
        log("Deadlock fix demo started (tryLock with timeout)");
        DeadlockDemo demo = new DeadlockDemo();
        demo.runDeadlockFix(this::log);
    }

    private void runImmutabilityDemo() {
        tvLogOutput.setText("");
        log("Immutability demo started");

        // Tariff is immutable: fields are final and there are no setters
        Tariff tariff = new Tariff(201, 300, 33.10);
        log("Tariff created: " + tariff.getFromUnits() + "-" + tariff.getToUnits()
                + " @ Rs " + tariff.getRate());
        log("Tariff is immutable: fields are final, no setter methods exist.");
        log("Appliance is mutable: setters can change watts, hours, etc.");
    }
}