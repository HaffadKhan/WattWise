package com.wattwise;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.wattwise.logic.ForecastEngine;
import com.wattwise.logic.SlabAdvisor;
import com.wattwise.model.Tariff;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for ForecastEngine and SlabAdvisor.
 */
public class ForecastEngineTest {

    @Test
    public void forecastUnits_midCycle() {
        ForecastEngine engine = new ForecastEngine();
        // 100 units in 15 days of a 30-day cycle → 200 forecast
        assertEquals(200.0, engine.forecastUnits(100, 15, 30), 0.01);
    }

    @Test
    public void dailyAverage_midCycle() {
        ForecastEngine engine = new ForecastEngine();
        assertEquals(6.67, engine.dailyAverage(100, 15), 0.01);
    }

    @Test
    public void slabAdvisor_unitsToNextSlab() {
        List<Tariff> slabs = new ArrayList<>();
        slabs.add(new Tariff(1, 100, 22.44));
        slabs.add(new Tariff(101, 200, 28.91));
        slabs.add(new Tariff(201, 300, 33.10));

        SlabAdvisor advisor = new SlabAdvisor();
        assertEquals(86, advisor.unitsToNextSlab(114, slabs));
    }

    @Test
    public void slabAdvisor_forecastCrossesNextSlab() {
        List<Tariff> slabs = new ArrayList<>();
        slabs.add(new Tariff(1, 100, 22.44));
        slabs.add(new Tariff(101, 200, 28.91));
        slabs.add(new Tariff(201, 300, 33.10));

        SlabAdvisor advisor = new SlabAdvisor();
        assertTrue(advisor.forecastCrossesNextSlab(250, slabs));
    }
}