package com.wattwise.concurrency;

import com.wattwise.model.MeterReading;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Thread-safe queue for passing new readings from the UI thread to AlertMonitorThread.
 * Demonstrates inter-thread communication using wait() and notify().
 */
public class ReadingQueue {

    private final Queue<MeterReading> queue = new LinkedList<>();
    private final int maxSize;

    public ReadingQueue(int maxSize) {
        this.maxSize = maxSize;
    }

    /**
     * Producer method: adds a reading and notifies waiting consumers.
     * Blocks if the queue is full.
     */
    public synchronized void put(MeterReading reading) throws InterruptedException {
        while (queue.size() >= maxSize) {
            wait();
        }
        queue.add(reading);
        notifyAll();
    }

    /**
     * Consumer method: removes and returns a reading, waiting if empty.
     */
    public synchronized MeterReading take() throws InterruptedException {
        while (queue.isEmpty()) {
            wait();
        }
        MeterReading reading = queue.poll();
        notifyAll();
        return reading;
    }

    /**
     * Non-blocking poll used for shutdown or quick checks.
     */
    public synchronized MeterReading poll() {
        return queue.poll();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    public synchronized int size() {
        return queue.size();
    }
}