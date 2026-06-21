package com.tamzhakopi.kasir.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity Menu — daftar produk yang dijual. Lihat PRD §4.
 * kategori: COFFEE | NON_COFFEE | TEA.
 */
@Entity(tableName = "menu")
public class Menu {

    public static final String KATEGORI_COFFEE = "COFFEE";
    public static final String KATEGORI_NON_COFFEE = "NON_COFFEE";
    public static final String KATEGORI_TEA = "TEA";

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String nama = "";

    /** Harga jual dalam rupiah (tanpa desimal). */
    public int hargaJual;

    /** COFFEE | NON_COFFEE | TEA */
    @NonNull
    public String kategori = KATEGORI_COFFEE;

    public Menu() { }

    public Menu(@NonNull String nama, int hargaJual, @NonNull String kategori) {
        this.nama = nama;
        this.hargaJual = hargaJual;
        this.kategori = kategori;
    }
}
