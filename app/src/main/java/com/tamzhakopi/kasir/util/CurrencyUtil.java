package com.tamzhakopi.kasir.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Format rupiah konsisten tanpa desimal, mis. {@code Rp 10.000}. Lihat PRD §5 poin 8.
 */
public final class CurrencyUtil {

    private CurrencyUtil() { }

    private static final DecimalFormat FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("id", "ID"));
        symbols.setGroupingSeparator('.');
        FORMAT = new DecimalFormat("#,###", symbols);
    }

    /** Contoh: {@code format(10000)} → {@code "Rp 10.000"}. */
    public static String format(long rupiah) {
        return "Rp " + FORMAT.format(rupiah);
    }

    /** Tanpa prefix "Rp", mis. untuk input field. */
    public static String formatAngka(long rupiah) {
        return FORMAT.format(rupiah);
    }

    /** Mengubah teks ber-titik (mis. "10.000") menjadi angka. */
    public static int parse(String teks) {
        if (teks == null) return 0;
        String bersih = teks.replaceAll("[^0-9]", "");
        if (bersih.isEmpty()) return 0;
        try {
            return Integer.parseInt(bersih);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
