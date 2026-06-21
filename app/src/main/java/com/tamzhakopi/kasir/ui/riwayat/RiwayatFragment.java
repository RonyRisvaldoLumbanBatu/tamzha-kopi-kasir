package com.tamzhakopi.kasir.ui.riwayat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.tamzhakopi.kasir.R;

/**
 * Layar 9 — Riwayat. Ringkasan harian + daftar transaksi, ketuk baris → detail struk.
 * Lihat PRD §6 & milestone M6.
 */
public class RiwayatFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_riwayat, container, false);
    }
}
