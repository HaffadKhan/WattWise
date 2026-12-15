package com.wattwise.concurrency;

import android.os.Handler;
import android.os.Looper;

/**
 * Background worker that simulates report analysis off the UI thread.
 * Demonstrates multithreading using Executor/Thread.
 */
public class ReportWorker {

    public interface Callback {
        void onProgress(int percent);

        void onComplete();
    }

    public void runWork(final Callback callback) {
        Thread worker = new Thread(() -> {
            Handler mainHandler = new Handler(Looper.getMainLooper());
            for (int i = 0; i <= 100; i += 10) {
                final int progress = i;
                mainHandler.post(() -> callback.onProgress(progress));
                try {
                    Thread.sleep(150);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            mainHandler.post(callback::onComplete);
        });
        worker.start();
    }
}