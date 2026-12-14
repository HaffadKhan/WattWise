package com.wattwise.adt;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic stack implementation backed by an ArrayList.
 * Used for "Undo last reading" functionality (LIFO).
 *
 * @param <T> element type
 */
public class ReadingStack<T> implements DataStructure<T> {

    private final List<T> items = new ArrayList<>();

    @Override
    public void push(T element) {
        items.add(element);
    }

    @Override
    public T pop() {
        if (items.isEmpty()) {
            return null;
        }
        return items.remove(items.size() - 1);
    }

    @Override
    public T peek() {
        if (items.isEmpty()) {
            return null;
        }
        return items.get(items.size() - 1);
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