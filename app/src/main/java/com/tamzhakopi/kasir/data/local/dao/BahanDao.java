package com.tamzhakopi.kasir.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.tamzhakopi.kasir.data.local.entity.Bahan;

import java.util.List;

@Dao
public interface BahanDao {

    @Insert
    long insert(Bahan bahan);

    @Insert
    void insertAll(List<Bahan> bahanList);

    @Update
    void update(Bahan bahan);

    @Delete
    void delete(Bahan bahan);

    @Query("SELECT * FROM bahan ORDER BY nama")
    LiveData<List<Bahan>> getAll();

    @Query("SELECT * FROM bahan WHERE id = :id")
    Bahan getById(long id);

    /** Tambah stok bahan (dipakai saat pembelian bahan). Lihat PRD §5 poin 3. */
    @Query("UPDATE bahan SET stok = stok + :jumlah WHERE id = :bahanId")
    void tambahStok(long bahanId, double jumlah);

    /** Kurangi stok bahan sesuai pemakaian resep saat penjualan; boleh minus agar tak memblokir jualan. */
    @Query("UPDATE bahan SET stok = stok - :jumlah WHERE id = :bahanId")
    void kurangiStok(long bahanId, double jumlah);

    /** Bahan yang stoknya di bawah ambang (penanda "Menipis"). */
    @Query("SELECT * FROM bahan WHERE stok <= :ambang ORDER BY stok")
    LiveData<List<Bahan>> getMenipis(double ambang);
}
