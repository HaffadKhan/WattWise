package com.wattwise;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.wattwise.logic.TipsProvider;
import com.wattwise.model.Appliance;
import com.wattwise.model.Tariff;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for TipsProvider.
 */
public class TipsProviderTest {

    @Test
    public void slabTip_returnsRemainingUnits() {
        List<Tariff> slabs = new ArrayList<>();
        slabs.add(new Tariff(1, 100, 22.44));
        slabs.add(new Tariff(101, 200, 28.91));
        slabs.add(new Tariff(201, 300, 33.10));

        TipsProvider provider = new TipsProvider();
        String tip = provider.slabTip(114, 114, slabs);
        assertTrue(tip.contains("86"));
    }

    @Test
    public void topApplianceTip_showsSharePercent() {
        List<Appliance> appliances = new ArrayList<>();
        appliances.add(new Appliance(1, 1, "AC", 900, 4, 1, 30));
        appliances.add(new Appliance(2, 1, "Fans", 70, 10, 3, 30));

        TipsProvider provider = new TipsProvider();
        String tip = provider.topApplianceTip(appliances, 171);
        assertTrue(tip.contains("AC"));
        assertTrue(tip.contains("%"));
    }

    @Test
    public void generalTips_returnsThreeTips() {
        TipsProvider provider = new TipsProvider();
        assertEquals(3, provider.generalTips().size());
    }
}