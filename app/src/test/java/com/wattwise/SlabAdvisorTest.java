package com.wattwise;

import static org.junit.Assert.assertEquals;

import com.wattwise.logic.SlabAdvisor;
import com.wattwise.model.Tariff;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for SlabAdvisor.
 */
public class SlabAdvisorTest {

    private List<Tariff> createSlabs() {
        List<Tariff> slabs = new ArrayList<>();
        slabs.add(new Tariff(1, 100, 22.44));
        slabs.add(new Tariff(101, 200, 28.91));
        slabs.add(new Tariff(201, 300, 33.10));
        return slabs;
    }

    @Test
    public void unitsToNextSlab_114Units_returns86() {
        SlabAdvisor advisor = new SlabAdvisor();
        assertEquals(86, advisor.unitsToNextSlab(114, createSlabs()));
    }

    @Test
    public void unitsToNextSlab_250Units_returns50() {
        SlabAdvisor advisor = new SlabAdvisor();
        assertEquals(50, advisor.unitsToNextSlab(250, createSlabs()));
    }

    @Test
    public void unitsToNextSlab_inLastSlab_returnsZero() {
        SlabAdvisor advisor = new SlabAdvisor();
        assertEquals(0, advisor.unitsToNextSlab(350, createSlabs()));
    }
}