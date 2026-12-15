package com.wattwise.concurrency;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Manages a ReentrantLock around database writes to demonstrate explicit locking.
 */
public final class ResourceLockManager {

    private static final ReentrantLock DB_WRITE_LOCK = new ReentrantLock();

    private ResourceLockManager() {
    }

    public static void lockDbWrite() {
        DB_WRITE_LOCK.lock();
    }

    public static void unlockDbWrite() {
        DB_WRITE_LOCK.unlock();
    }

    public static boolean tryLockDbWrite(long timeoutMs) {
        try {
            return DB_WRITE_LOCK.tryLock(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}