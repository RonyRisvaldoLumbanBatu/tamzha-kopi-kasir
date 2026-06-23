package com.tamzhakopi.kasir.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.tamzhakopi.kasir.data.local.entity.Transaksi;
import com.tamzhakopi.kasir.data.local.entity.TransaksiWithCount;

import java.util.List;

@Dao
public interface TransaksiDao {

    @Insert
    long insert(Transaksi transaksi);

    @Query("SELECT * FROM transaksi ORDER BY tanggal DESC")
    LiveData<List<Transaksi>> getAll();

    @Query("SELECT * FROM transaksi WHERE tanggal BETWEEN :dari AND :sampai ORDER BY tanggal DESC")
    LiveData<List<Transaksi>> getBetween(long dari, long sampai);

    @Query("SELECT * FROM transaksi WHERE id = :id")
    Transaksi getById(long id);

    @Query("SELECT * FROM transaksi ORDER BY tanggal DESC LIMIT 1")
    Transaksi getLatest();

    @Query("SELECT t.id, t.tanggal, t.total, t.bayar, t.kembalian, COALESCE(SUM(it.qty), 0) AS totalItems " +
           "FROM transaksi t " +
           "LEFT JOIN item_transaksi it ON t.id = it.transaksiId " +
           "GROUP BY t.id " +
           "ORDER BY t.tanggal DESC")
    LiveData<List<TransaksiWithCount>> getAllWithCount();

    @Query("SELECT t.id, t.tanggal, t.total, t.bayar, t.kembalian, COALESCE(SUM(it.qty), 0) AS totalItems " +
           "FROM transaksi t " +
           "LEFT JOIN item_transaksi it ON t.id = it.transaksiId " +
           "WHERE t.tanggal BETWEEN :dari AND :sampai " +
           "GROUP BY t.id " +
           "ORDER BY t.tanggal DESC")
    LiveData<List<TransaksiWithCount>> getBetweenWithCount(long dari, long sampai);

    /** Uang masuk pada periode = Σ Transaksi.total. Lihat PRD §5 poin 7. */
    @Query("SELECT COALESCE(SUM(total), 0) FROM transaksi WHERE tanggal BETWEEN :dari AND :sampai")
    LiveData<Integer> totalMasukBetween(long dari, long sampai);

    /** Penjualan harian untuk grafik (Dashboard, M5). */
    @Query("SELECT STRFTIME('%Y-%m-%d', datetime(tanggal/1000, 'unixepoch')) AS tanggalStr, SUM(total) AS total " +
            "FROM transaksi WHERE tanggal BETWEEN :dari AND :sampai " +
            "GROUP BY tanggalStr ORDER BY tanggalStr ASC")
    LiveData<List<PenjualanHarian>> getPenjualanHarian(long dari, long sampai);

    @Query("DELETE FROM transaksi")
    void deleteAll();

    @Query("DELETE FROM item_transaksi")
    void deleteAllItems();

    /** Proyeksi penjualan per hari (Dashboard). */
    class PenjualanHarian {
        public String tanggalStr;
        public int total;
    }
}
