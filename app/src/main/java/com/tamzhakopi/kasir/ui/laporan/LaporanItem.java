package com.tamzhakopi.kasir.ui.laporan;

/**
 * Model data gabungan untuk item baris rincian laporan (Penjualan / Pengeluaran).
 */
public class LaporanItem {
    public final long id;
    public final long tanggal;
    public final String nama;
    public final int jumlah;
    public final boolean isMasuk;

    public LaporanItem(long id, long tanggal, String nama, int jumlah, boolean isMasuk) {
        this.id = id;
        this.tanggal = tanggal;
        this.nama = nama;
        this.jumlah = jumlah;
        this.isMasuk = isMasuk;
    }
}
