package com.tamzhakopi.kasir.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity Bahan — bahan baku. Stok diubah manual (MVP). Lihat PRD §4 & §5.
 * satuan: gr | ml | pcs | lembar.
 */
@Entity(tableName = "bahan")
public class Bahan {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String nama = "";

    /** gr | ml | pcs | lembar */
    @NonNull
    public String satuan = "pcs";

    /** Stok saat ini (diubah manual / lewat pembelian bahan). */
    public double stok;

    /** Harga beli per satuan (rupiah). */
    public int hargaBeli;

    public Bahan() { }

    public Bahan(@NonNull String nama, @NonNull String satuan, double stok, int hargaBeli) {
        this.nama = nama;
        this.satuan = satuan;
        this.stok = stok;
        this.hargaBeli = hargaBeli;
    }
}
