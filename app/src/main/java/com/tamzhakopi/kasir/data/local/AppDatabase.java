package com.tamzhakopi.kasir.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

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
import com.tamzhakopi.kasir.data.local.entity.Pengeluaran;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Database Room aplikasi (offline-first). Lihat PRD §2 & §4.
 * Saat pertama dibuat, tabel menu diisi data seed (lihat {@link SeedData}).
 */
@Database(
        entities = {
                Menu.class,
                Bahan.class,
                MenuBahan.class,
                Transaksi.class,
                ItemTransaksi.class,
                Pengeluaran.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract MenuDao menuDao();
    public abstract BahanDao bahanDao();
    public abstract MenuBahanDao menuBahanDao();
    public abstract TransaksiDao transaksiDao();
    public abstract ItemTransaksiDao itemTransaksiDao();
    public abstract PengeluaranDao pengeluaranDao();

    private static final String DB_NAME = "tamzha_kopi.db";
    /**
     * Executor tunggal untuk operasi DB di latar belakang (Room melarang akses di main thread).
     * Single-thread = operasi tulis berurutan, jadi mis. simpan transaksi pasti selesai sebelum
     * Struk membaca transaksi terakhir (menghindari race condition).
     */
    public static final ExecutorService databaseWriteExecutor =
            Executors.newSingleThreadExecutor();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME)
                            .addCallback(SEED_CALLBACK)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /** Mengisi data seed saat database pertama kali dibuat. */
    private static final Callback SEED_CALLBACK = new Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                INSTANCE.menuDao().insertAll(SeedData.menuTamzhaKopi());
                INSTANCE.bahanDao().insertAll(SeedData.bahanTamzhaKopi());
            });
        }
    };
}
