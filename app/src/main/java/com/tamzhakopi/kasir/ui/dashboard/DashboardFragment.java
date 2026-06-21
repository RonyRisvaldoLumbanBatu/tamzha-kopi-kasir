package com.tamzhakopi.kasir.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.tamzhakopi.kasir.R;

/**
 * Layar 5 — Dashboard. Toggle minggu/bulan, kartu masuk/keluar/selisih,
 * grafik harian (MPAndroidChart), menu terlaris, ikon export → Laporan.
 * Lihat PRD §6 & milestone M5.
 */
public class DashboardFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Ikon export → buka layar Laporan.
        View btnExport = view.findViewById(R.id.btn_export);
        if (btnExport != null) {
            btnExport.setOnClickListener(v ->
                    Navigation.findNavController(v).navigate(R.id.action_dashboard_to_laporan));
        }
    }
}
