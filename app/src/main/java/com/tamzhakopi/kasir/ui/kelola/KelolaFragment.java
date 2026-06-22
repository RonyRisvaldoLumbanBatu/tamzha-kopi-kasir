package com.tamzhakopi.kasir.ui.kelola;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.material.snackbar.Snackbar;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;

/**
 * Layar 10 — Kelola (hub). 3 kartu: Kelola Menu, Kelola Bahan, Catat Pengeluaran.
 * Lihat PRD §6.
 */
public class KelolaFragment extends Fragment {

    private TamzhaRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_kelola, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new TamzhaRepository(requireContext());

        view.findViewById(R.id.card_menu).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_kelola_to_menu));
        view.findViewById(R.id.card_bahan).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_kelola_to_bahan));
        view.findViewById(R.id.card_pengeluaran).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_kelola_to_pengeluaran));

        view.findViewById(R.id.btn_hapus_riwayat).setOnClickListener(this::showKonfirmasiHapus);
    }

    private void showKonfirmasiHapus(View v) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Hapus Semua Riwayat?")
                .setMessage("Tindakan ini akan menghapus seluruh data transaksi secara permanen dan tidak bisa dibatalkan.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    repository.hapusSemuaRiwayat();
                    Snackbar.make(v, "Semua riwayat berhasil dihapus", Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
