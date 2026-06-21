package com.tamzhakopi.kasir.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity Transaksi — satu penjualan. Lihat PRD §4 & §5.
 * kembalian = bayar − total (validasi bayar ≥ total).
 */
@Entity(tableName = "transaksi")
public class Transaksi {

    @PrimaryKey(autoGenerate = true)
    public long id;

    /** Waktu transaksi (epoch millis). */
    public long tanggal;

    /** Total belanja (rupiah). */
    public int total;

    /** Uang diterima (rupiah). */
    public int bayar;

    /** Kembalian = bayar − total. */
    public int kembalian;

    public Transaksi() { }

    public Transaksi(long tanggal, int total, int bayar, int kembalian) {
        this.tanggal = tanggal;
        this.total = total;
        this.bayar = bayar;
        this.kembalian = kembalian;
    }
}
