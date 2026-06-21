package com.tamzhakopi.kasir.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.tamzhakopi.kasir.data.local.entity.MenuBahan;

import java.util.List;

@Dao
public interface MenuBahanDao {

    @Insert
    long insert(MenuBahan menuBahan);

    @Insert
    void insertAll(List<MenuBahan> rows);

    @Delete
    void delete(MenuBahan menuBahan);

    @Query("DELETE FROM menu_bahan WHERE menuId = :menuId")
    void deleteByMenu(long menuId);

    @Query("SELECT * FROM menu_bahan WHERE menuId = :menuId")
    LiveData<List<MenuBahan>> getResepByMenu(long menuId);

    /**
     * HPP / modal per menu = Σ (takaran × Bahan.hargaBeli). Lihat PRD §5 poin 4.
     * Mengembalikan 0 bila menu belum punya resep.
     */
    @Query("SELECT COALESCE(SUM(mb.takaran * b.hargaBeli), 0) " +
            "FROM menu_bahan mb JOIN bahan b ON b.id = mb.bahanId " +
            "WHERE mb.menuId = :menuId")
    int hitungHpp(long menuId);
}
