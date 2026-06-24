package com.tamzhakopi.kasir.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Unit test format & parse rupiah (PRD §5 poin 8: "Rp 10.000", tanpa desimal).
 */
public class CurrencyUtilTest {

    @Test
    public void format_pakaiTitikRibuan() {
        assertEquals("Rp 10.000", CurrencyUtil.format(10000));
        assertEquals("Rp 2.450.000", CurrencyUtil.format(2450000));
        assertEquals("Rp 0", CurrencyUtil.format(0));
    }

    @Test
    public void formatAngka_tanpaPrefixRp() {
        assertEquals("45.000", CurrencyUtil.formatAngka(45000));
    }

    @Test
    public void parse_buangNonDigit() {
        assertEquals(45000, CurrencyUtil.parse("Rp 45.000"));
        assertEquals(45000, CurrencyUtil.parse("45.000"));
        assertEquals(0, CurrencyUtil.parse(""));
        assertEquals(0, CurrencyUtil.parse(null));
    }

    @Test
    public void formatLaluParse_konsisten() {
        int nilai = 1630000;
        assertEquals(nilai, CurrencyUtil.parse(CurrencyUtil.format(nilai)));
    }
}
