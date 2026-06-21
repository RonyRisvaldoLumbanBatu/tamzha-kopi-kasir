package com.tamzhakopi.kasir.ui.kelola.menu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.tamzhakopi.kasir.R;

/**
 * Layar 11 — Kelola/Tambah Menu. Form nama, harga, kategori, editor resep,
 * estimasi HPP. Lihat PRD §5 (HPP = Σ takaran × hargaBeli) & milestone M3.
 */
public class KelolaMenuFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_kelola_menu, container, false);
    }
}
