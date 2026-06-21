package com.tamzhakopi.kasir.data.local.entity;

/**
 * Proyeksi Transaksi beserta jumlah item (qty) terjual.
 * Memudahkan menampilkan detail jumlah item di list Riwayat.
 */
public class TransaksiWithCount {

    public long id;
    public long tanggal;
    public int total;
    public int bayar;
    public int kembalian;
    public int totalItems;

    public TransaksiWithCount() { }

    public TransaksiWithCount(long id, long tanggal, int total, int bayar, int kembalian, int totalItems) {
        this.id = id;
        this.tanggal = tanggal;
        this.total = total;
        this.bayar = bayar;
        this.kembalian = kembalian;
        this.totalItems = totalItems;
    }
}
