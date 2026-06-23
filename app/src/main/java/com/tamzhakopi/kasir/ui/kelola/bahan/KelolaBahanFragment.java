package com.tamzhakopi.kasir.ui.kelola.bahan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.databinding.DialogAddEditBahanBinding;
import com.tamzhakopi.kasir.databinding.FragmentKelolaBahanBinding;
import com.tamzhakopi.kasir.viewmodel.KelolaBahanViewModel;

public class KelolaBahanFragment extends Fragment {

    private FragmentKelolaBahanBinding binding;
    private KelolaBahanViewModel viewModel;
    private KelolaBahanAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentKelolaBahanBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(KelolaBahanViewModel.class);

        setupRecyclerView();
        setupFAB();
        observeViewModel();
    }

    private void setupRecyclerView() {
        adapter = new KelolaBahanAdapter(this::showAddEditBahanDialog);
        binding.rvKelolaBahan.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvKelolaBahan.setAdapter(adapter);
    }

    private void setupFAB() {
        binding.fabAddBahan.setOnClickListener(v -> showAddEditBahanDialog(null));
    }

    private void observeViewModel() {
        viewModel.getAllBahan().observe(getViewLifecycleOwner(), bahans -> {
            adapter.setBahanList(bahans);
        });
    }

    private void showAddEditBahanDialog(@Nullable Bahan bahan) {
        DialogAddEditBahanBinding dialogBinding = DialogAddEditBahanBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogBinding.getRoot())
                .create();

        // Setup Satuan Spinner
        String[] satuanOpsi = {"gr", "ml", "pcs", "lembar"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, satuanOpsi);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerSatuan.setAdapter(spinnerAdapter);

        // Populate values if edit mode
        if (bahan != null) {
            dialogBinding.tvDialogTitle.setText("Edit Bahan");
            dialogBinding.etBahanNama.setText(bahan.nama);
            dialogBinding.etBahanStok.setText(String.valueOf(bahan.stok));
            dialogBinding.etBahanHargaBeli.setText(String.valueOf(bahan.hargaBeli));
            dialogBinding.btnDeleteBahan.setVisibility(View.VISIBLE);

            // Match Satuan
            for (int i = 0; i < satuanOpsi.length; i++) {
                if (satuanOpsi[i].equals(bahan.satuan)) {
                    dialogBinding.spinnerSatuan.setSelection(i);
                    break;
                }
            }
        }

        // Delete Button action
        dialogBinding.btnDeleteBahan.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Hapus Bahan?")
                    .setMessage("Tindakan ini akan menghapus bahan baku ini secara permanen dari database.")
                    .setPositiveButton("Hapus", (d, which) -> {
                        viewModel.hapusBahan(bahan);
                        dialog.dismiss();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

        // Save Button action
        dialogBinding.btnSaveBahan.setOnClickListener(v -> {
            String nama = dialogBinding.etBahanNama.getText().toString().trim();
            String stokStr = dialogBinding.etBahanStok.getText().toString().trim();
            String hargaStr = dialogBinding.etBahanHargaBeli.getText().toString().trim();

            if (nama.isEmpty()) {
                Toast.makeText(requireContext(), "Nama bahan tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (stokStr.isEmpty()) {
                Toast.makeText(requireContext(), "Stok tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (hargaStr.isEmpty()) {
                Toast.makeText(requireContext(), "Harga beli tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                return;
            }

            double stok;
            int hargaBeli;
            try {
                stok = Double.parseDouble(stokStr);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Stok tidak valid!", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                hargaBeli = Integer.parseInt(hargaStr);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Harga beli tidak valid!", Toast.LENGTH_SHORT).show();
                return;
            }

            String satuan = satuanOpsi[dialogBinding.spinnerSatuan.getSelectedItemPosition()];

            Bahan targetBahan = (bahan == null) ? new Bahan() : bahan;
            targetBahan.nama = nama;
            targetBahan.satuan = satuan;
            targetBahan.stok = stok;
            targetBahan.hargaBeli = hargaBeli;

            viewModel.simpanBahan(targetBahan);
            Toast.makeText(requireContext(), "Bahan baku berhasil disimpan!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
