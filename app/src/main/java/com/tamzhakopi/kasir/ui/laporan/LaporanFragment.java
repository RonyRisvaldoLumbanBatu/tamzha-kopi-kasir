package com.tamzhakopi.kasir.ui.laporan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.tamzhakopi.kasir.R;

/**
 * Layar 14 — Laporan Keuangan. Periode, total masuk/keluar/selisih, rincian,
 * tombol Export ke Excel (CSV default / XLSX). Lihat PRD §10 & milestone M7.
 */
public class LaporanFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_laporan, container, false);
    }
}
