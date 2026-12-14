package com.wattwise.adt;

import java.util.LinkedList;

/**
 * Generic queue implementation backed by a LinkedList.
 * Used for passing new readings from the UI thread to AlertMonitorThread (FIFO).
 *
 * @param <T> element type
 */
public class LinkedReadingQueue<T> implements DataStructure<T> {

    private final LinkedList<T> items = new LinkedList<>();

    @Override
    public void push(T element) {
        items.addLast(element);
    }

    @Override
    public T pop() {
        if (items.isEmpty()) {
            return null;
        }
        return items.removeFirst();
    }

    @Override
    public T peek() {
        if (items.isEmpty()) {
            return null;
        }
        return items.getFirst();
    }

    @Override
    public boolean isEmpty() {
        return items.isEmpty();
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public void clear() {
        items.clear();
    }
}