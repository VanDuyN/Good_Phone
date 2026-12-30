package com.example.goodphone.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.domain.PhoneComparison.Field;
import com.example.goodphone.domain.PhoneComparison.Row;

import org.junit.Test;

import java.util.Collections;

public class PhoneComparisonTest {
    private final Product first = phone();
    private final Product second = phone();

    @Test
    public void marksOnlyTheLinesThatDiffer() {
        first.specs.ram = "8 GB";
        second.specs.ram = "12 GB";
        first.specs.network = "5G";
        second.specs.network = "5G";

        PhoneComparison phones = new PhoneComparison(first, second);
        assertEquals(2, phones.rows.size());
        assertEquals(1, phones.differences().size());
        Row ram = phones.differences().get(0);
        assertEquals(Field.RAM, ram.field);
        assertEquals("8 GB", ram.first);
        assertEquals("12 GB", ram.second);
        assertFalse(phones.rows.get(1).isDifferent);
    }

    @Test
    public void capitalsAndSpacesAreNoDifference() {
        first.specs.wifi = "Wi-Fi 6 ";
        second.specs.wifi = "wi-fi\n 6";
        assertTrue(new PhoneComparison(first, second).differences().isEmpty());
    }

    @Test
    public void aValueOnOneSideOnlyIsADifference() {
        first.specs.gps = "GPS";
        second.specs.gps = "";
        Row gps = new PhoneComparison(first, second).differences().get(0);
        assertEquals("", gps.second);
    }

    @Test
    public void linesNobodyFilledInAreLeftOut() {
        first.specs.audio = "  ";
        second.specs = null;
        assertEquals(Collections.emptyList(), new PhoneComparison(first, second).rows);
    }

    private static Product phone() {
        Product phone = new Product();
        phone.specs = new ProductSpecs();
        return phone;
    }
}
