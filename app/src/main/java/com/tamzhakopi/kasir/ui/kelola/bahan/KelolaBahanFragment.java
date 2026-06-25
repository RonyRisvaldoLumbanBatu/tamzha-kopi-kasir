package com.tamzhakopi.kasir.ui.kelola.bahan;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;

import java.util.List;

public class KelolaBahanFragment extends Fragment {

    private TamzhaRepository repository;
    private BahanAdapter adapter;
    private static final String[] SATUAN_OPTIONS = {"gr", "ml", "pcs", "lembar"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_kelola_bahan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new TamzhaRepository(requireContext());

        // Setup kembali
        view.findViewById(R.id.btn_kembali).setOnClickListener(v -> 
                Navigation.findNavController(v).navigateUp());

        // Setup RecyclerView
        RecyclerView rvBahan = view.findViewById(R.id.rv_bahan);
        rvBahan.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BahanAdapter(this::showDialogEditBahan);
        rvBahan.setAdapter(adapter);

        // Load data
        TextView tvEmpty = view.findViewById(R.id.tv_empty_bahan);
        repository.getBahan().observe(getViewLifecycleOwner(), list -> {
            adapter.setList(list);
            boolean kosong = list == null || list.isEmpty();
            rvBahan.setVisibility(kosong ? View.GONE : View.VISIBLE);
            tvEmpty.setVisibility(kosong ? View.VISIBLE : View.GONE);
        });

        // Setup Pencarian
        EditText etCari = view.findViewById(R.id.et_cari_bahan);
        etCari.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Tambah Bahan
        view.findViewById(R.id.btn_tambah_bahan).setOnClickListener(v -> showDialogTambahBahan(view));
    }

    private void showDialogTambahBahan(View rootView) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_tambah_edit_bahan, null);
        TextView tvTitle = dialogView.findViewById(R.id.dialog_title);
        tvTitle.setText("Tambah Bahan Baku");

        TextInputEditText etNama = dialogView.findViewById(R.id.et_nama_bahan);
        AutoCompleteTextView actvSatuan = dialogView.findViewById(R.id.actv_satuan);
        TextInputEditText etStok = dialogView.findViewById(R.id.et_stok);
        TextInputEditText etHargaBeli = dialogView.findViewById(R.id.et_harga_beli);

        // Setup dropdown satuan
        ArrayAdapter<String> satuanAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, SATUAN_OPTIONS);
        actvSatuan.setAdapter(satuanAdapter);
        actvSatuan.setText(SATUAN_OPTIONS[0], false); // default to gr

        new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String nama = etNama.getText() != null ? etNama.getText().toString().trim() : "";
                    String satuan = actvSatuan.getText().toString();
                    String stokStr = etStok.getText() != null ? etStok.getText().toString().trim() : "0";
                    String hargaStr = etHargaBeli.getText() != null ? etHargaBeli.getText().toString().trim() : "0";

                    if (nama.isEmpty()) {
                        Snackbar.make(rootView, "Nama bahan tidak boleh kosong", Snackbar.LENGTH_SHORT).show();
                        return;
                    }

                    double stok = stokStr.isEmpty() ? 0 : Double.parseDouble(stokStr);
                    int hargaBeli = hargaStr.isEmpty() ? 0 : Integer.parseInt(hargaStr);

                    Bahan baru = new Bahan(nama, satuan, stok, hargaBeli);
                    repository.simpanBahan(baru);
                    Snackbar.make(rootView, "Bahan baku berhasil ditambahkan", Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showDialogEditBahan(Bahan bahan) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_tambah_edit_bahan, null);
        TextView tvTitle = dialogView.findViewById(R.id.dialog_title);
        tvTitle.setText("Edit Bahan Baku");

        TextInputEditText etNama = dialogView.findViewById(R.id.et_nama_bahan);
        AutoCompleteTextView actvSatuan = dialogView.findViewById(R.id.actv_satuan);
        TextInputEditText etStok = dialogView.findViewById(R.id.et_stok);
        TextInputEditText etHargaBeli = dialogView.findViewById(R.id.et_harga_beli);

        // Populate fields
        etNama.setText(bahan.nama);
        etStok.setText(String.valueOf(bahan.stok));
        etHargaBeli.setText(String.valueOf(bahan.hargaBeli));

        // Setup dropdown satuan
        ArrayAdapter<String> satuanAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, SATUAN_OPTIONS);
        actvSatuan.setAdapter(satuanAdapter);
        actvSatuan.setText(bahan.satuan, false);

        new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String nama = etNama.getText() != null ? etNama.getText().toString().trim() : "";
                    String satuan = actvSatuan.getText().toString();
                    String stokStr = etStok.getText() != null ? etStok.getText().toString().trim() : "0";
                    String hargaStr = etHargaBeli.getText() != null ? etHargaBeli.getText().toString().trim() : "0";

                    if (nama.isEmpty()) {
                        View view = getView();
                        if (view != null) {
                            Snackbar.make(view, "Nama bahan tidak boleh kosong", Snackbar.LENGTH_SHORT).show();
                        }
                        return;
                    }

                    double stok = stokStr.isEmpty() ? 0 : Double.parseDouble(stokStr);
                    int hargaBeli = hargaStr.isEmpty() ? 0 : Integer.parseInt(hargaStr);

                    bahan.nama = nama;
                    bahan.satuan = satuan;
                    bahan.stok = stok;
                    bahan.hargaBeli = hargaBeli;

                    repository.updateBahan(bahan);
                    View view = getView();
                    if (view != null) {
                        Snackbar.make(view, "Bahan baku berhasil diubah", Snackbar.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .setNeutralButton("Hapus", (dialog, which) -> showKonfirmasiHapus(bahan))
                .show();
    }

    private void showKonfirmasiHapus(Bahan bahan) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Hapus Bahan?")
                .setMessage("Apakah Anda yakin ingin menghapus bahan \"" + bahan.nama + "\"? Tindakan ini juga akan menghapus resep terkait bahan ini.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    repository.hapusBahan(bahan);
                    View view = getView();
                    if (view != null) {
                        Snackbar.make(view, "Bahan baku berhasil dihapus", Snackbar.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", (dialog, which) -> showDialogEditBahan(bahan))
                .show();
    }
}
