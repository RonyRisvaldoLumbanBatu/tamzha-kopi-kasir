package com.tamzhakopi.kasir.ui.pembayaran;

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
 * Layar 7 — Pembayaran. Total, input uang diterima, tombol cepat, kembalian.
 * Selesai → simpan transaksi (DB-transaction) → Struk. Lihat PRD §5 & milestone M2.
 */
public class PembayaranFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pembayaran, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View btnSelesai = view.findViewById(R.id.btn_selesai);
        if (btnSelesai != null) {
            btnSelesai.setOnClickListener(v ->
                    Navigation.findNavController(v).navigate(R.id.action_pembayaran_to_struk));
        }
    }
}
