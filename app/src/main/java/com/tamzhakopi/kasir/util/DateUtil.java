package com.tamzhakopi.kasir.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Bantuan tanggal: format tampilan + rentang epoch millis untuk periode
 * "minggu ini" / "bulan ini" yang dipakai Dashboard & Laporan (PRD §5 poin 7).
 */
public final class DateUtil {

    private DateUtil() { }

    private static final Locale ID = new Locale("id", "ID");
    private static final SimpleDateFormat TANGGAL = new SimpleDateFormat("dd MMM yyyy", ID);
    private static final SimpleDateFormat TANGGAL_JAM = new SimpleDateFormat("dd MMM yyyy, HH:mm", ID);

    public static String formatTanggal(long epochMillis) {
        return TANGGAL.format(epochMillis);
    }

    public static String formatTanggalJam(long epochMillis) {
        return TANGGAL_JAM.format(epochMillis);
    }

    /** [awal, akhir] epoch millis untuk hari ini. */
    public static long[] rentangHariIni() {
        Calendar c = awalHari();
        long awal = c.getTimeInMillis();
        c.add(Calendar.DAY_OF_MONTH, 1);
        long akhir = c.getTimeInMillis() - 1;
        return new long[]{awal, akhir};
    }

    /** [awal, akhir] epoch millis untuk minggu berjalan (Senin–Minggu). */
    public static long[] rentangMingguIni() {
        Calendar c = awalHari();
        c.setFirstDayOfWeek(Calendar.MONDAY);
        c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        long awal = c.getTimeInMillis();
        c.add(Calendar.DAY_OF_MONTH, 7);
        long akhir = c.getTimeInMillis() - 1;
        return new long[]{awal, akhir};
    }

    /** [awal, akhir] epoch millis untuk bulan berjalan. */
    public static long[] rentangBulanIni() {
        Calendar c = awalHari();
        c.set(Calendar.DAY_OF_MONTH, 1);
        long awal = c.getTimeInMillis();
        c.add(Calendar.MONTH, 1);
        long akhir = c.getTimeInMillis() - 1;
        return new long[]{awal, akhir};
    }

    private static Calendar awalHari() {
        Calendar c = Calendar.getInstance(ID);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }
}
