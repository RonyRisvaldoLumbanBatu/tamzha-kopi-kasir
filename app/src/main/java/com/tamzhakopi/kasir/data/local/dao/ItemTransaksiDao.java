package com.tamzhakopi.kasir.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;

import java.util.List;

@Dao
public interface ItemTransaksiDao {

    @Insert
    void insertAll(List<ItemTransaksi> items);

    @Query("SELECT * FROM item_transaksi WHERE transaksiId = :transaksiId")
    List<ItemTransaksi> getByTransaksi(long transaksiId);

    /**
     * Menu terlaris pada periode (untuk Dashboard). Lihat PRD §6 layar 5.
     * Mengembalikan nama menu + total qty, diurutkan terbanyak.
     */
    @Query("SELECT it.namaMenu AS namaMenu, SUM(it.qty) AS totalQty " +
            "FROM item_transaksi it JOIN transaksi t ON t.id = it.transaksiId " +
            "WHERE t.tanggal BETWEEN :dari AND :sampai " +
            "GROUP BY it.namaMenu ORDER BY totalQty DESC LIMIT :limit")
    List<MenuTerlaris> getMenuTerlaris(long dari, long sampai, int limit);

    /** Versi LiveData untuk Dashboard (M5). */
    @Query("SELECT it.namaMenu AS namaMenu, SUM(it.qty) AS totalQty " +
            "FROM item_transaksi it JOIN transaksi t ON t.id = it.transaksiId " +
            "WHERE t.tanggal BETWEEN :dari AND :sampai " +
            "GROUP BY it.namaMenu ORDER BY totalQty DESC LIMIT :limit")
    androidx.lifecycle.LiveData<List<MenuTerlaris>> getMenuTerlarisLiveData(long dari, long sampai, int limit);

    /** Proyeksi hasil query menu terlaris. */
    class MenuTerlaris {
        public String namaMenu;
        public int totalQty;
    }
}
