package com.tamzhakopi.kasir.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.tamzhakopi.kasir.data.local.entity.Transaksi;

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

    /** Uang masuk pada periode = Σ Transaksi.total. Lihat PRD §5 poin 7. */
    @Query("SELECT COALESCE(SUM(total), 0) FROM transaksi WHERE tanggal BETWEEN :dari AND :sampai")
    LiveData<Integer> totalMasukBetween(long dari, long sampai);

    /** Penjualan harian untuk grafik. */
    @Query("SELECT STRFTIME('%Y-%m-%d', datetime(tanggal/1000, 'unixepoch')) AS tanggalStr, SUM(total) AS total " +
            "FROM transaksi WHERE tanggal BETWEEN :dari AND :sampai " +
            "GROUP BY tanggalStr ORDER BY tanggalStr ASC")
    LiveData<List<PenjualanHarian>> getPenjualanHarian(long dari, long sampai);

    class PenjualanHarian {
        public String tanggalStr;
        public int total;
    }
}
