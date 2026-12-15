package com.wattwise.concurrency;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Demonstrates a real deadlock with two locks and the fix using tryLock/timeout.
 * Used by LabDemoActivity for viva.
 */
public class DeadlockDemo {

    private final ReentrantLock lockA = new ReentrantLock();
    private final ReentrantLock lockB = new ReentrantLock();

    /**
     * Runs the deadlock scenario. Two threads each hold one lock and wait for the other.
     * This method returns after starting threads; the deadlock is visible in logs.
     */
    public void runDeadlockScenario(final LogCallback callback) {
        Thread t1 = new Thread(() -> {
            callback.log("Thread 1: trying to acquire Lock A");
            lockA.lock();
            callback.log("Thread 1: acquired Lock A");
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {
            }
            callback.log("Thread 1: trying to acquire Lock B (will block)");
            lockB.lock();
            callback.log("Thread 1: acquired Lock B");
            lockB.unlock();
            lockA.unlock();
        });

        Thread t2 = new Thread(() -> {
            callback.log("Thread 2: trying to acquire Lock B");
            lockB.lock();
            callback.log("Thread 2: acquired Lock B");
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {
            }
            callback.log("Thread 2: trying to acquire Lock A (will block)");
            lockA.lock();
            callback.log("Thread 2: acquired Lock A");
            lockA.unlock();
            lockB.unlock();
        });

        t1.start();
        t2.start();
    }

    /**
     * Runs the fixed version using tryLock with timeout and lock ordering.
     */
    public void runDeadlockFix(final LogCallback callback) {
        Thread t1 = new Thread(() -> {
            try {
                if (lockA.tryLock(300, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                    try {
                        callback.log("Thread 1 (fix): acquired Lock A");
                        Thread.sleep(200);
                        if (lockB.tryLock(300, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                            try {
                                callback.log("Thread 1 (fix): acquired Lock B");
                            } finally {
                                lockB.unlock();
                            }
                        } else {
                            callback.log("Thread 1 (fix): could not get Lock B, released Lock A");
                        }
                    } finally {
                        lockA.unlock();
                    }
                } else {
                    callback.log("Thread 1 (fix): could not get Lock A");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread t2 = new Thread(() -> {
            try {
                if (lockB.tryLock(300, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                    try {
                        callback.log("Thread 2 (fix): acquired Lock B");
                        Thread.sleep(200);
                        if (lockA.tryLock(300, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                            try {
                                callback.log("Thread 2 (fix): acquired Lock A");
                            } finally {
                                lockA.unlock();
                            }
                        } else {
                            callback.log("Thread 2 (fix): could not get Lock A, released Lock B");
                        }
                    } finally {
                        lockB.unlock();
                    }
                } else {
                    callback.log("Thread 2 (fix): could not get Lock B");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        t1.start();
        t2.start();
    }

    public interface LogCallback {
        void log(String message);
    }
}