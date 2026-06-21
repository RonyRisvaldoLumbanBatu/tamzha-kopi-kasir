package com.tamzhakopi.kasir.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.tamzhakopi.kasir.data.local.entity.Menu;

import java.util.List;

@Dao
public interface MenuDao {

    @Insert
    long insert(Menu menu);

    @Insert
    void insertAll(List<Menu> menus);

    @Update
    void update(Menu menu);

    @Delete
    void delete(Menu menu);

    @Query("SELECT * FROM menu ORDER BY kategori, nama")
    LiveData<List<Menu>> getAll();

    @Query("SELECT * FROM menu WHERE kategori = :kategori ORDER BY nama")
    LiveData<List<Menu>> getByKategori(String kategori);

    @Query("SELECT * FROM menu WHERE id = :id")
    Menu getById(long id);

    @Query("SELECT COUNT(*) FROM menu")
    int count();

    @Query("SELECT * FROM menu ORDER BY id DESC") // Sementara diurutkan berdasarkan ID atau kolom penjualan Anda jika ada
    LiveData<List<Menu>> getMenuTerlaris();
}


