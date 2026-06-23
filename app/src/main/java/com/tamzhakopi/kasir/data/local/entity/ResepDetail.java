package com.tamzhakopi.kasir.data.local.entity;

/**
 * POJO untuk menampung data gabungan dari tabel MenuBahan dan Bahan.
 * Digunakan untuk menampilkan resep beserta nama dan info bahan terkait di UI.
 */
public class ResepDetail {
    public long id;
    public long menuId;
    public long bahanId;
    public double takaran;

    // Joined from Bahan
    public String namaBahan;
    public String satuanBahan;
    public int hargaBeliBahan;
}
