package com.tamzhakopi.kasir.ui.kelola;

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
 * Layar 10 — Kelola (hub). 3 kartu: Kelola Menu, Kelola Bahan, Catat Pengeluaran.
 * Lihat PRD §6.
 */
public class KelolaFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_kelola, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.card_menu).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_kelola_to_menu));
        view.findViewById(R.id.card_bahan).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_kelola_to_bahan));
        view.findViewById(R.id.card_pengeluaran).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_kelola_to_pengeluaran));
    }
}
