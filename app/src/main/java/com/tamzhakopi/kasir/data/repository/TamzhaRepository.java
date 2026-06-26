package com.tamzhakopi.kasir.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.tamzhakopi.kasir.data.local.AppDatabase;
import com.tamzhakopi.kasir.data.local.dao.BahanDao;
import com.tamzhakopi.kasir.data.local.dao.ItemTransaksiDao;
import com.tamzhakopi.kasir.data.local.dao.MenuBahanDao;
import com.tamzhakopi.kasir.data.local.dao.MenuDao;
import com.tamzhakopi.kasir.data.local.dao.PengeluaranDao;
import com.tamzhakopi.kasir.data.local.dao.TransaksiDao;
import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.data.local.entity.MenuBahan;
import com.tamzhakopi.kasir.data.local.entity.ResepDetail;
import com.tamzhakopi.kasir.data.local.entity.Pengeluaran;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;
import com.tamzhakopi.kasir.data.local.entity.TransaksiWithCount;

import java.util.List;

/**
 * Satu pintu akses data untuk seluruh ViewModel (pola MVVM, PRD §2).
 * Operasi tulis dijalankan di background lewat {@link AppDatabase#databaseWriteExecutor}.
 */
public class TamzhaRepository {

    private final AppDatabase db;
    private final MenuDao menuDao;
    private final BahanDao bahanDao;
    private final MenuBahanDao menuBahanDao;
    private final TransaksiDao transaksiDao;
    private final ItemTransaksiDao itemTransaksiDao;
    private final PengeluaranDao pengeluaranDao;

    public TamzhaRepository(Context context) {
        db = AppDatabase.getInstance(context);
        menuDao = db.menuDao();
        bahanDao = db.bahanDao();
        menuBahanDao = db.menuBahanDao();
        transaksiDao = db.transaksiDao();
        itemTransaksiDao = db.itemTransaksiDao();
        pengeluaranDao = db.pengeluaranDao();
    }

    // ===== Menu & Bahan =====
    public LiveData<List<Menu>> getMenu() { return menuDao.getAll(); }
    public LiveData<List<Menu>> getMenuByKategori(String kategori) { return menuDao.getByKategori(kategori); }
    public LiveData<List<Bahan>> getBahan() { return bahanDao.getAll(); }
    public LiveData<List<Bahan>> getBahanMenipis(double ambang) { return bahanDao.getMenipis(ambang); }

    public void simpanMenu(Menu menu) {
        AppDatabase.databaseWriteExecutor.execute(() -> menuDao.insert(menu));
    }

    public void simpanMenuDenganResep(Menu menu, List<MenuBahan> resep) {
        AppDatabase.databaseWriteExecutor.execute(() -> db.runInTransaction(() -> {
            long menuId;
            if (menu.id == 0) {
                menuId = menuDao.insert(menu);
            } else {
                menuDao.update(menu);
                menuId = menu.id;
                menuBahanDao.deleteByMenu(menuId);
            }
            for (MenuBahan mb : resep) {
                mb.menuId = menuId;
            }
            menuBahanDao.insertAll(resep);
        }));
    }

    public void hapusMenu(Menu menu) {
        AppDatabase.databaseWriteExecutor.execute(() -> menuDao.delete(menu));
    }

    public void simpanBahan(Bahan bahan) {
        AppDatabase.databaseWriteExecutor.execute(() -> bahanDao.insert(bahan));
    }

    public void updateBahan(Bahan bahan) {
        AppDatabase.databaseWriteExecutor.execute(() -> bahanDao.update(bahan));
    }

    public void hapusBahan(Bahan bahan) {
        AppDatabase.databaseWriteExecutor.execute(() -> bahanDao.delete(bahan));
    }

    public LiveData<List<ResepDetail>> getResepDetailByMenu(long menuId) {
        return menuBahanDao.getResepDetailByMenu(menuId);
    }

    // ===== Transaksi (PRD §5 poin 6) =====

    /**
     * Simpan transaksi + semua item dalam SATU DB-transaction, lalu kurangi stok bahan
     * sesuai resep tiap menu (takaran × qty). Snapshot nama & harga ada di tiap
     * {@link ItemTransaksi}; stok boleh jadi minus agar penjualan tidak terblokir.
     */
    public void simpanTransaksi(Transaksi transaksi, List<ItemTransaksi> items) {
        AppDatabase.databaseWriteExecutor.execute(() -> db.runInTransaction(() -> {
            long transaksiId = transaksiDao.insert(transaksi);
            for (ItemTransaksi item : items) {
                item.transaksiId = transaksiId;
            }
            itemTransaksiDao.insertAll(items);

            for (ItemTransaksi item : items) {
                for (ResepDetail resep : menuBahanDao.getResepDetailByMenuSync(item.menuId)) {
                    bahanDao.kurangiStok(resep.bahanId, resep.takaran * item.qty);
                }
            }
        }));
    }

    public LiveData<List<Transaksi>> getRiwayat() { return transaksiDao.getAll(); }

    // ===== Pengeluaran (PRD §5 poin 3) =====

    /**
     * Catat pengeluaran. Bila jenis = BELI_BAHAN dan bahanId terisi,
     * stok bahan ditambah jumlahBahan — keduanya dalam satu DB-transaction.
     */
    public void catatPengeluaran(Pengeluaran pengeluaran) {
        AppDatabase.databaseWriteExecutor.execute(() -> db.runInTransaction(() -> {
            pengeluaranDao.insert(pengeluaran);
            if (Pengeluaran.JENIS_BELI_BAHAN.equals(pengeluaran.jenis)
                    && pengeluaran.bahanId != null
                    && pengeluaran.jumlahBahan != null) {
                bahanDao.tambahStok(pengeluaran.bahanId, pengeluaran.jumlahBahan);
            }
        }));
    }

    public LiveData<List<Pengeluaran>> getPengeluaran() { return pengeluaranDao.getAll(); }

    // ===== Agregasi Dashboard / Laporan (PRD §5 poin 7) =====
    public LiveData<Integer> totalMasuk(long dari, long sampai) {
        return transaksiDao.totalMasukBetween(dari, sampai);
    }

    public LiveData<Integer> totalKeluar(long dari, long sampai) {
        return pengeluaranDao.totalKeluarBetween(dari, sampai);
    }

    public LiveData<List<Transaksi>> getTransaksiBetween(long dari, long sampai) {
        return transaksiDao.getBetween(dari, sampai);
    }

    public LiveData<List<Pengeluaran>> getPengeluaranBetween(long dari, long sampai) {
        return pengeluaranDao.getBetween(dari, sampai);
    }

    public LiveData<List<TransaksiWithCount>> getRiwayatWithCount() {
        return transaksiDao.getAllWithCount();
    }

    public LiveData<List<TransaksiWithCount>> getRiwayatBetweenWithCount(long dari, long sampai) {
        return transaksiDao.getBetweenWithCount(dari, sampai);
    }

    public void hapusSemuaRiwayat() {
        AppDatabase.databaseWriteExecutor.execute(() -> db.runInTransaction(() -> {
            transaksiDao.deleteAllItems();
            transaksiDao.deleteAll();
        }));
    }

    // ===== Dashboard (M5) =====
    public LiveData<List<TransaksiDao.PenjualanHarian>> getPenjualanHarian(long dari, long sampai) {
        return transaksiDao.getPenjualanHarian(dari, sampai);
    }

    public LiveData<List<ItemTransaksiDao.MenuTerlaris>> getMenuTerlaris(long dari, long sampai, int limit) {
        return itemTransaksiDao.getMenuTerlarisLiveData(dari, sampai, limit);
    }
}
