package com.wattwise;

import static org.junit.Assert.assertEquals;

import com.wattwise.util.GenericUtils;

import org.junit.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Tests for GenericUtils.findMax() demonstrating compile-time type safety.
 */
public class GenericUtilsTest {

    @Test
    public void findMax_integers() {
        List<Integer> numbers = Arrays.asList(10, 25, 7, 40, 18);
        Integer max = GenericUtils.findMax(numbers, Integer::compareTo);
        assertEquals(Integer.valueOf(40), max);
    }

    @Test
    public void findMax_strings() {
        List<String> words = Arrays.asList("alpha", "beta", "gamma");
        String max = GenericUtils.findMax(words, String::compareTo);
        assertEquals("gamma", max);
    }

    @Test
    public void findMax_emptyList_returnsNull() {
        List<Double> empty = Arrays.asList();
        Double max = GenericUtils.findMax(empty, Double::compareTo);
        assertEquals(null, max);
    }
}