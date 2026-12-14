package com.wattwise.adt;

/**
 * Generic abstract data type interface.
 * Demonstrates ADT abstraction and generics (LIS Topics 8 and 10).
 *
 * @param <T> element type
 */
public interface DataStructure<T> {

    void push(T element);

    T pop();

    T peek();

    boolean isEmpty();

    int size();

    void clear();
}