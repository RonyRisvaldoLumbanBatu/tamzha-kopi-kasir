package com.tamzhakopi.kasir.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.tamzhakopi.kasir.data.local.entity.Pengeluaran;

import java.util.List;

@Dao
public interface PengeluaranDao {

    @Insert
    long insert(Pengeluaran pengeluaran);

    @Query("SELECT * FROM pengeluaran ORDER BY tanggal DESC")
    LiveData<List<Pengeluaran>> getAll();

    @Query("SELECT * FROM pengeluaran WHERE tanggal BETWEEN :dari AND :sampai ORDER BY tanggal DESC")
    LiveData<List<Pengeluaran>> getBetween(long dari, long sampai);

    /** Uang keluar pada periode = Σ Pengeluaran.jumlah. Lihat PRD §5 poin 7. */
    @Query("SELECT COALESCE(SUM(jumlah), 0) FROM pengeluaran WHERE tanggal BETWEEN :dari AND :sampai")
    LiveData<Integer> totalKeluarBetween(long dari, long sampai);
}
