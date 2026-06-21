package com.tamzhakopi.kasir.ui.kelola.bahan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.tamzhakopi.kasir.R;

/**
 * Layar 12 — Kelola Bahan. Daftar bahan + stok, penanda "Menipis", CRUD bahan.
 * Lihat PRD §6 & milestone M3.
 */
public class KelolaBahanFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_kelola_bahan, container, false);
    }
}
