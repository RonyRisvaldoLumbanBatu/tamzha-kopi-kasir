package com.tamzhakopi.kasir.ui.laporan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.tamzhakopi.kasir.databinding.FragmentLaporanBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;
import com.tamzhakopi.kasir.util.DateUtil;
import com.tamzhakopi.kasir.util.ExcelExporter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Layar 14 — Laporan Keuangan. Periode, total masuk/keluar/selisih, rincian,
 * tombol Export ke Excel (.xlsx). Lihat PRD §10 & milestone M7.
 */
public class LaporanFragment extends Fragment {

    private FragmentLaporanBinding binding;
    private LaporanViewModel viewModel;
    private LaporanAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLaporanBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(LaporanViewModel.class);

        setupHeader();
        setupSpinner();
        setupRecyclerView();
        observeViewModel();
        setupExportButton();
    }

    private void setupHeader() {
        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
    }

    private void setupSpinner() {
        String[] opsiPeriode = {"Hari ini", "Minggu ini", "Bulan ini"};
        ArrayAdapter<String> adapterPeriode = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, opsiPeriode);
        binding.spinnerPeriode.setAdapter(adapterPeriode);
        
        // Atur default "Bulan ini"
        binding.spinnerPeriode.setText("Bulan ini", false);

        binding.spinnerPeriode.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            viewModel.updatePeriode(selected);
        });
    }

    private void setupRecyclerView() {
        adapter = new LaporanAdapter();
        binding.rvRincian.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRincian.setAdapter(adapter);
    }

    private void observeViewModel() {
        viewModel.getTotalMasuk().observe(getViewLifecycleOwner(), masuk -> {
            int nilai = masuk != null ? masuk : 0;
            binding.tvTotalMasuk.setText(CurrencyUtil.format(nilai));
            updateSelisih();
        });

        viewModel.getTotalKeluar().observe(getViewLifecycleOwner(), keluar -> {
            int nilai = keluar != null ? keluar : 0;
            binding.tvTotalKeluar.setText(CurrencyUtil.format(nilai));
            updateSelisih();
        });

        viewModel.getRincian().observe(getViewLifecycleOwner(), list -> {
            if (list == null || list.isEmpty()) {
                binding.rvRincian.setVisibility(View.GONE);
                binding.tvEmpty.setVisibility(View.VISIBLE);
            } else {
                binding.rvRincian.setVisibility(View.VISIBLE);
                binding.tvEmpty.setVisibility(View.GONE);
                adapter.submitList(list);
            }
        });
    }

    private void updateSelisih() {
        Integer masuk = viewModel.getTotalMasuk().getValue();
        Integer keluar = viewModel.getTotalKeluar().getValue();
        int m = masuk != null ? masuk : 0;
        int k = keluar != null ? keluar : 0;
        int selisih = m - k;
        binding.tvSelisihLaba.setText(CurrencyUtil.format(selisih));
    }

    private void setupExportButton() {
        binding.btnExportExcel.setOnClickListener(v -> {
            List<LaporanItem> items = viewModel.getRincian().getValue();
            if (items == null || items.isEmpty()) {
                Toast.makeText(requireContext(), "Tidak ada data untuk diexport", Toast.LENGTH_SHORT).show();
                return;
            }

            // Kumpulkan data ke format baris
            List<String[]> rows = new ArrayList<>();
            for (LaporanItem item : items) {
                String tanggal = DateUtil.formatTanggal(item.tanggal);
                String jenis = item.isMasuk ? "Masuk" : "Keluar";
                String keterangan = item.nama;
                // Angka mentah agar di Excel jadi sel numerik (bisa dijumlah), bukan teks.
                String masuk = item.isMasuk ? String.valueOf(item.jumlah) : "0";
                String keluar = !item.isMasuk ? String.valueOf(item.jumlah) : "0";
                rows.add(new String[]{tanggal, jenis, keterangan, masuk, keluar});
            }

            // Ekspor ke .xlsx
            String nameOfPeriode = viewModel.getPeriode().getValue();
            if (nameOfPeriode == null) nameOfPeriode = "Laporan";
            String rawFileName = "Laporan_Keuangan_" + nameOfPeriode.replace(" ", "_") + "_" + System.currentTimeMillis() + ".xlsx";
            
            File file;
            try {
                file = ExcelExporter.exportXlsx(requireContext(), rawFileName, ExcelExporter.HEADER_LAPORAN, rows);
            } catch (Throwable t) {
                // Library .xlsx (POI) bisa gagal di sebagian perangkat. Fallback ke CSV
                // yang ringan & pasti berhasil — tetap bisa dibuka di Excel/Spreadsheet.
                try {
                    String csvName = rawFileName.replace(".xlsx", ".csv");
                    file = ExcelExporter.exportCsv(requireContext(), csvName, ExcelExporter.HEADER_LAPORAN, rows);
                    Toast.makeText(requireContext(),
                            "Diexport sebagai CSV (bisa dibuka di Excel)", Toast.LENGTH_SHORT).show();
                } catch (Throwable t2) {
                    Toast.makeText(requireContext(), "Gagal export: " + t2.getMessage(), Toast.LENGTH_LONG).show();
                    return;
                }
            }
            shareFile(file);
        });
    }

    private void shareFile(File file) {
        try {
            Uri uri = FileProvider.getUriForFile(
                    requireContext(),
                    requireContext().getPackageName() + ".fileprovider",
                    file
            );

            String mime = file.getName().endsWith(".csv")
                    ? "text/csv"
                    : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(mime);
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Bagikan Laporan"));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Gagal membagikan file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
