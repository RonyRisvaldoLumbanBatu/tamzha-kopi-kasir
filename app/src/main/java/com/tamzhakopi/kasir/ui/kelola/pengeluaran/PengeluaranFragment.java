package com.tamzhakopi.kasir.ui.kelola.pengeluaran;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.tamzhakopi.kasir.R;

/**
 * Layar 13 — Catat Pengeluaran. Jenis, pilih bahan, jumlah, biaya, tanggal.
 * Bila BELI_BAHAN → tambah stok bahan terkait (satu DB-transaction).
 * Lihat PRD §5 poin 3 & milestone M4.
 */
public class PengeluaranFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pengeluaran, container, false);
    }
}
