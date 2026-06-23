package com.tamzhakopi.kasir.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.data.local.entity.Pengeluaran;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;

import java.util.List;

/**
 * ViewModel untuk Layar 13 — Catat Pengeluaran.
 * Menjembatani PengeluaranFragment (View) dengan TamzhaRepository.
 * Lihat PRD §5 poin 3 & milestone M4.
 */
public class PengeluaranViewModel extends AndroidViewModel {

    private final TamzhaRepository repository;
    private final LiveData<List<Bahan>> daftarBahan;

    public PengeluaranViewModel(@NonNull Application application) {
        super(application);
        repository = new TamzhaRepository(application);
        daftarBahan = repository.getBahan();
    }

    /** Daftar bahan untuk diisi ke dropdown "Bahan yang dibeli". */
    public LiveData<List<Bahan>> getDaftarBahan() {
        return daftarBahan;
    }

    /**
     * Simpan pengeluaran. Bila jenis = BELI_BAHAN, repository otomatis
     * menambah stok bahan terkait dalam satu DB-transaction.
     */
    public void simpanPengeluaran(Pengeluaran pengeluaran) {
        repository.catatPengeluaran(pengeluaran);
    }
}
