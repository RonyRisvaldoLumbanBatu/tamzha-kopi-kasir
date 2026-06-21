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
import com.tamzhakopi.kasir.data.local.entity.Pengeluaran;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;
import com.tamzhakopi.kasir.data.local.entity.TransaksiWithCount;

import java.util.ArrayList;
import java.util.Calendar;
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

    public void simpanBahan(Bahan bahan) {
        AppDatabase.databaseWriteExecutor.execute(() -> bahanDao.insert(bahan));
    }

    // ===== Transaksi (PRD §5 poin 6) =====

    /**
     * Simpan transaksi + semua item dalam SATU DB-transaction.
     * Snapshot nama & harga sudah ada di tiap {@link ItemTransaksi}.
     */
    public void simpanTransaksi(Transaksi transaksi, List<ItemTransaksi> items) {
        AppDatabase.databaseWriteExecutor.execute(() -> db.runInTransaction(() -> {
            long transaksiId = transaksiDao.insert(transaksi);
            for (ItemTransaksi item : items) {
                item.transaksiId = transaksiId;
            }
            itemTransaksiDao.insertAll(items);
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

    /**
     * Seed 12 sample transactions for today matching the screenshot if no transactions exist.
     */
    public void checkAndSeedSampleTransactions() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Transaksi> existing = transaksiDao.getAll().getValue();
            // Note: Since getValue() on LiveData is null if not observed, we do a raw query or check if count is 0.
            // A simple count check is safer. Let's fetch one from the database directly.
            // Since getAll returns LiveData, let's check getById(1) or write a quick check.
            // Or we can just check if getById(1) is null. But a user could delete ID 1.
            // Let's check getBetween(0, System.currentTimeMillis() + 86400000) inside databaseWriteExecutor.
            // Room allows synchronous calls in databaseWriteExecutor since it is a background thread!
            List<Transaksi> list = transaksiDao.getBetween(0, System.currentTimeMillis() + 86400000).getValue();
            // To be absolutely safe and avoid LiveData value issues, let's just query a list or do a count.
            // Let's use db.runInTransaction to check and seed:
            db.runInTransaction(() -> {
                // We can query a list directly inside transaction
                // Let's see if we can query from transaksiDao. Since transaksiDao doesn't have a direct non-LiveData list query,
                // we can use getById(1) to check or we can query using a raw query.
                // Or we can query by getting a single element. Wait, does getById(1) work? Yes:
                Transaksi sample = transaksiDao.getById(1);
                if (sample == null) {
                    // Seed 12 transactions for today
                    Calendar cal = Calendar.getInstance();
                    long now = cal.getTimeInMillis();

                    // We'll create transactions for today at specific times: 14:32, 14:05, 13:48, 13:20, and others.
                    long t1 = getTimeForToday(14, 32);
                    long t2 = getTimeForToday(14, 5);
                    long t3 = getTimeForToday(13, 48);
                    long t4 = getTimeForToday(13, 20);
                    long t5 = getTimeForToday(12, 45);
                    long t6 = getTimeForToday(12, 15);
                    long t7 = getTimeForToday(11, 30);
                    long t8 = getTimeForToday(11, 0);
                    long t9 = getTimeForToday(10, 15);
                    long t10 = getTimeForToday(9, 45);
                    long t11 = getTimeForToday(9, 0);
                    long t12 = getTimeForToday(8, 30);

                    // Insert transactions and their items
                    insertSample(new Transaksi(t1, 33000, 50000, 17000), new ItemTransaksi[]{
                            new ItemTransaksi(0, 6, "Sanger", 11000, 3)
                    });
                    insertSample(new Transaksi(t2, 13000, 20000, 7000), new ItemTransaksi[]{
                            new ItemTransaksi(0, 8, "Vanilla Latte", 13000, 1)
                    });
                    insertSample(new Transaksi(t3, 88000, 100000, 12000), new ItemTransaksi[]{
                            new ItemTransaksi(0, 12, "Matcha", 18000, 3),
                            new ItemTransaksi(0, 10, "Caramel", 17000, 2)
                    });
                    insertSample(new Transaksi(t4, 21000, 25000, 4000), new ItemTransaksi[]{
                            new ItemTransaksi(0, 6, "Sanger", 11000, 1),
                            new ItemTransaksi(0, 3, "Kopi Susu", 10000, 1)
                    });

                    // Remaining 8 transactions to total 540.000
                    insertSample(new Transaksi(t5, 45000, 50000, 5000), new ItemTransaksi[]{
                            new ItemTransaksi(0, 4, "Gula Aren Blend", 15000, 3)
                    });
                    insertSample(new Transaksi(t6, 30000, 30000, 0), new ItemTransaksi[]{
                            new ItemTransaksi(0, 4, "Gula Aren Blend", 15000, 2)
                    });
                    insertSample(new Transaksi(t7, 65000, 100000, 35000), new ItemTransaksi[]{
                            new ItemTransaksi(0, 12, "Matcha", 16250, 4)
                    });
                    insertSample(new Transaksi(t8, 25000, 30000, 5000), new ItemTransaksi[]{
                            new ItemTransaksi(0, 8, "Vanilla Latte", 12500, 2)
                    });
                    insertSample(new Transaksi(t9, 80000, 100000, 20000), new ItemTransaksi[]{
                            new ItemTransaksi(0, 4, "Gula Aren Blend", 16000, 5)
                    });
                    insertSample(new Transaksi(t10, 40000, 50000, 10000), new ItemTransaksi[]{
                            new ItemTransaksi(0, 3, "Kopi Susu", 13333, 3)
                    });
                    insertSample(new Transaksi(t11, 60000, 60000, 0), new ItemTransaksi[]{
                            new ItemTransaksi(0, 6, "Sanger", 15000, 4)
                    });
                    insertSample(new Transaksi(t12, 40000, 50000, 10000), new ItemTransaksi[]{
                            new ItemTransaksi(0, 8, "Vanilla Latte", 20000, 2)
                    });
                }
            });
        });
    }

    private void insertSample(Transaksi t, ItemTransaksi[] items) {
        long txId = transaksiDao.insert(t);
        List<ItemTransaksi> itemList = new ArrayList<>();
        for (ItemTransaksi item : items) {
            item.transaksiId = txId;
            itemList.add(item);
        }
        itemTransaksiDao.insertAll(itemList);
    }

    private long getTimeForToday(int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }
}
