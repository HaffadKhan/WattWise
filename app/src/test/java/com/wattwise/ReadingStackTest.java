package com.wattwise;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.wattwise.adt.ReadingStack;

import org.junit.Test;

/**
 * Tests for the generic ReadingStack (LIFO ADT).
 */
public class ReadingStackTest {

    @Test
    public void pushAndPop_lifoOrder() {
        ReadingStack<Integer> stack = new ReadingStack<>();
        stack.push(10);
        stack.push(20);
        stack.push(30);

        assertEquals(3, stack.size());
        assertEquals(Integer.valueOf(30), stack.pop());
        assertEquals(Integer.valueOf(20), stack.pop());
        assertEquals(Integer.valueOf(10), stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    public void pop_empty_returnsNull() {
        ReadingStack<String> stack = new ReadingStack<>();
        assertNull(stack.pop());
    }

    @Test
    public void peek_doesNotRemove() {
        ReadingStack<String> stack = new ReadingStack<>();
        stack.push("first");
        assertEquals("first", stack.peek());
        assertEquals(1, stack.size());
    }
}