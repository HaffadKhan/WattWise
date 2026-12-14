package com.wattwise.util;

import java.util.Comparator;
import java.util.List;

/**
 * Generic helper methods demonstrating compile-time type safety (LIS Topic 8).
 */
public final class GenericUtils {

    private GenericUtils() {
    }

    /**
     * Finds the maximum element in a list using the provided comparator.
     */
    public static <T> T findMax(List<T> list, Comparator<T> comparator) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        T max = list.get(0);
        for (T item : list) {
            if (comparator.compare(item, max) > 0) {
                max = item;
            }
        }
        return max;
    }
}