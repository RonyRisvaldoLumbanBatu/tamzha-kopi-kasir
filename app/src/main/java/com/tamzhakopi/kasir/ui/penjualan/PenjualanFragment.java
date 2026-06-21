package com.tamzhakopi.kasir.ui.penjualan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.Menu;

/**
 * Layar 6 — Penjualan. Cari, kategori, grid menu, ringkasan pesanan, tombol Bayar.
 * Keranjang in-memory, hitung total. Lihat PRD §6 & milestone M2.
 */
public class PenjualanFragment extends Fragment {

    private PenjualanViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_penjualan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(PenjualanViewModel.class);

        View btnBayar = view.findViewById(R.id.btn_bayar);
        if (btnBayar != null) {
            btnBayar.setOnClickListener(v -> {
                // Dummy: Tambah 1 menu kopi agar keranjang tidak kosong saat testing
                viewModel.tambahItem(new Menu("Kopi Susu Test", 15000, Menu.KATEGORI_COFFEE));
                
                Navigation.findNavController(v).navigate(R.id.action_penjualan_to_pembayaran);
            });
        }
    }
}
