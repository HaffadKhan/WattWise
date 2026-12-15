package com.wattwise;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.wattwise.adt.LinkedReadingQueue;

import org.junit.Test;

/**
 * Tests for the generic LinkedReadingQueue (FIFO ADT).
 */
public class LinkedReadingQueueTest {

    @Test
    public void pushAndPop_fifoOrder() {
        LinkedReadingQueue<String> queue = new LinkedReadingQueue<>();
        queue.push("A");
        queue.push("B");
        queue.push("C");

        assertEquals("A", queue.pop());
        assertEquals("B", queue.pop());
        assertEquals("C", queue.pop());
        assertTrue(queue.isEmpty());
    }

    @Test
    public void pop_empty_returnsNull() {
        LinkedReadingQueue<Integer> queue = new LinkedReadingQueue<>();
        assertNull(queue.pop());
    }

    @Test
    public void peek_returnsFirst() {
        LinkedReadingQueue<String> queue = new LinkedReadingQueue<>();
        queue.push("first");
        queue.push("second");
        assertEquals("first", queue.peek());
        assertEquals(2, queue.size());
    }
}