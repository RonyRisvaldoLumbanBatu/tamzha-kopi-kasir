package com.tamzhakopi.kasir.ui.pembayaran;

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
import com.tamzhakopi.kasir.ui.penjualan.PenjualanViewModel;

/**
 * Layar 7 — Pembayaran. Total, input uang diterima, tombol cepat, kembalian.
 * Selesai → simpan transaksi (DB-transaction) → Struk. Lihat PRD §5 & milestone M2.
 */
public class PembayaranFragment extends Fragment {

    private PenjualanViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pembayaran, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Menggunakan activity viewmodel agar data keranjang tersinkron dari PenjualanFragment
        viewModel = new ViewModelProvider(requireActivity()).get(PenjualanViewModel.class);

        View btnSelesai = view.findViewById(R.id.btn_selesai);
        if (btnSelesai != null) {
            btnSelesai.setOnClickListener(v -> {
                // Untuk sementara, kita anggap bayar pas (total == bayar)
                // karena UI input belum diimplementasikan lengkap di XML
                Integer total = viewModel.getTotalHarga().getValue();
                if (total != null && total > 0) {
                    viewModel.selesaikanTransaksi(total);
                    Navigation.findNavController(v).navigate(R.id.action_pembayaran_to_struk);
                }
            });
        }
    }
}
