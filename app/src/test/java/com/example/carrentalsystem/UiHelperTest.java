package com.example.carrentalsystem;

import org.junit.Test;

import static org.junit.Assert.*;

public class UiHelperTest {

    @Test
    public void safeReturnsFallbackForBlankOrNull() {
        assertEquals("-", UiHelper.safe(null, "-"));
        assertEquals("-", UiHelper.safe("   ", "-"));
        assertEquals("Xeno", UiHelper.safe("  Xeno  ", "-"));
    }

    @Test
    public void formatPricePrefixesCurrencyCleanly() {
        assertEquals("Price on request", UiHelper.formatPrice(null));
        assertEquals("Price on request", UiHelper.formatPrice("  "));
        assertEquals("Rs. 15000", UiHelper.formatPrice("15000"));
        assertEquals("Rs. 15,000", UiHelper.formatPrice("Rs. 15,000"));
        assertEquals("LKR 15000", UiHelper.formatPrice("LKR 15000"));
        assertEquals("$120", UiHelper.formatPrice("$120"));
    }

    @Test
    public void isPositiveNumberValidatesNumericStrings() {
        assertTrue(UiHelper.isPositiveNumber("5"));
        assertTrue(UiHelper.isPositiveNumber("15000.50"));
        assertFalse(UiHelper.isPositiveNumber("0"));
        assertFalse(UiHelper.isPositiveNumber("-3"));
        assertFalse(UiHelper.isPositiveNumber("abc"));
        assertFalse(UiHelper.isPositiveNumber(""));
        assertFalse(UiHelper.isPositiveNumber(null));
    }

    @Test
    public void calculateDaysBetweenHandlesValidAndInvalidDates() {
        assertEquals(1, UiHelper.calculateDaysBetween("2026-12-20", "2026-12-20"));
        assertEquals(3, UiHelper.calculateDaysBetween("2026-12-20", "2026-12-23"));
        assertEquals(-1, UiHelper.calculateDaysBetween("2026-12-23", "2026-12-20"));
        assertEquals(-1, UiHelper.calculateDaysBetween("invalid", "2026-12-20"));
        assertEquals(-1, UiHelper.calculateDaysBetween(null, "2026-12-20"));
    }

    @Test
    public void isDateRangeValidHandlesOrderedReversedAndLegacyFormats() {
        assertTrue(UiHelper.isDateRangeValid("2026-12-20", "2026-12-23"));
        assertTrue(UiHelper.isDateRangeValid("2026-12-20", "2026-12-20"));
        assertFalse(UiHelper.isDateRangeValid("2026-12-23", "2026-12-20"));
        assertTrue(UiHelper.isDateRangeValid("20/12/2026", "23/12/2026"));
    }
}
