package com.tamzhakopi.kasir.ui.dashboard;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.navigation.Navigation;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Layar 5 — Dashboard. Desain disesuaikan dengan permintaan user (Gambar 1).
 */
public class DashboardFragment extends Fragment {

    private TextView tvUangMasuk, tvUangKeluar, tvSelisihLaba;
    private MaterialButtonToggleGroup toggleGroup;
    private BarChart barChart;
    private LinearLayout containerTerlaris;
    private TamzhaRepository repository;

    private int nilaiMasuk = 0;
    private int nilaiKeluar = 0;
    private LiveData<Integer> liveDataMasuk;
    private LiveData<Integer> liveDataKeluar;
    private LiveData<List<com.tamzhakopi.kasir.data.local.dao.ItemTransaksiDao.MenuTerlaris>> liveDataTerlaris;
    private LiveData<List<com.tamzhakopi.kasir.data.local.dao.TransaksiDao.PenjualanHarian>> liveDataHarian;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new TamzhaRepository(requireActivity().getApplication());

        tvUangMasuk = view.findViewById(R.id.tv_uang_masuk);
        tvUangKeluar = view.findViewById(R.id.tv_uang_keluar);
        tvSelisihLaba = view.findViewById(R.id.tv_selisih_laba);
        toggleGroup = view.findViewById(R.id.toggleGroup);
        barChart = view.findViewById(R.id.barChart);
        containerTerlaris = view.findViewById(R.id.container_terlaris);

        loadDashboardData(true);

        if (toggleGroup != null) {
            toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (isChecked) {
                    loadDashboardData(checkedId == R.id.btn_minggu_ini);
                }
            });
        }

        View btnExport = view.findViewById(R.id.btn_export);
        if (btnExport != null) {
            btnExport.setOnClickListener(v ->
                    Navigation.findNavController(v).navigate(R.id.action_dashboard_to_laporan));
        }

        setupChart();
        setupMenuTerlaris();
    }

    private void loadDashboardData(boolean isMingguIni) {
        Calendar calendar = Calendar.getInstance();
        long sampai = calendar.getTimeInMillis();

        if (isMingguIni) {
            calendar.add(Calendar.DAY_OF_YEAR, -7);
        } else {
            calendar.add(Calendar.DAY_OF_YEAR, -30);
        }
        long dari = calendar.getTimeInMillis();

        // Bersihkan observer lama
        if (liveDataMasuk != null) liveDataMasuk.removeObservers(getViewLifecycleOwner());
        if (liveDataKeluar != null) liveDataKeluar.removeObservers(getViewLifecycleOwner());
        if (liveDataTerlaris != null) liveDataTerlaris.removeObservers(getViewLifecycleOwner());
        if (liveDataHarian != null) liveDataHarian.removeObservers(getViewLifecycleOwner());

        liveDataMasuk = repository.totalMasuk(dari, sampai);
        if (liveDataMasuk != null) {
            liveDataMasuk.observe(getViewLifecycleOwner(), masuk -> {
                nilaiMasuk = (masuk != null) ? masuk : 0;
                if (tvUangMasuk != null) tvUangMasuk.setText(CurrencyUtilformat(nilaiMasuk));
                updateSelisih();
            });
        }

        liveDataKeluar = repository.totalKeluar(dari, sampai);
        if (liveDataKeluar != null) {
            liveDataKeluar.observe(getViewLifecycleOwner(), keluar -> {
                nilaiKeluar = (keluar != null) ? keluar : 0;
                if (tvUangKeluar != null) tvUangKeluar.setText(CurrencyUtil.format(nilaiKeluar));
                updateSelisih();
            });
        }

        liveDataTerlaris = repository.getMenuTerlaris(dari, sampai, 5);
        if (liveDataTerlaris != null) {
            liveDataTerlaris.observe(getViewLifecycleOwner(), this::updateMenuTerlarisUI);
        }

        liveDataHarian = repository.getPenjualanHarian(dari, sampai);
        if (liveDataHarian != null) {
            liveDataHarian.observe(getViewLifecycleOwner(), this::updateChartUI);
        }
    }

    private void updateSelisih() {
        int selisih = nilaiMasuk - nilaiKeluar;
        if (tvSelisihLaba != null) {
            tvSelisihLaba.setText(CurrencyUtil.format(selisih));
        }
    }

    private void updateChartUI(List<com.tamzhakopi.kasir.data.local.dao.TransaksiDao.PenjualanHarian> data) {
        if (barChart == null) return;

        List<BarEntry> entries = new ArrayList<>();
        final List<String> labels = new ArrayList<>();

        if (data == null || data.isEmpty()) {
            barChart.clear();
            barChart.setNoDataText("Belum ada data penjualan");
            return;
        }

        for (int i = 0; i < data.size(); i++) {
            com.tamzhakopi.kasir.data.local.dao.TransaksiDao.PenjualanHarian item = data.get(i);
            entries.add(new BarEntry(i, item.total));
            // Ambil 5 karakter terakhir untuk label (MM-DD)
            String label = item.tanggalStr.length() > 5 ? item.tanggalStr.substring(5) : item.tanggalStr;
            labels.add(label);
        }

        BarDataSet dataSet = new BarDataSet(entries, "Penjualan");
        dataSet.setColor(Color.parseColor("#E2E2E0"));
        dataSet.setDrawValues(false);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        barChart.setData(barData);
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setDrawLabels(true);
        barChart.invalidate();
    }

    private void setupChart() {
        if (barChart == null) return;

        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setEnabled(false);
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.setScaleEnabled(false);
        barChart.setTouchEnabled(false);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setGranularity(1f);
    }

    private void updateMenuTerlarisUI(List<com.tamzhakopi.kasir.data.local.dao.ItemTransaksiDao.MenuTerlaris> data) {
        if (containerTerlaris == null) return;
        containerTerlaris.removeAllViews();

        if (data == null || data.isEmpty()) {
            TextView emptyText = new TextView(getContext());
            emptyText.setText("Belum ada data penjualan");
            emptyText.setTextColor(Color.GRAY);
            emptyText.setPadding(0, 20, 0, 20);
            containerTerlaris.addView(emptyText);
            return;
        }

        for (int i = 0; i < data.size(); i++) {
            com.tamzhakopi.kasir.data.local.dao.ItemTransaksiDao.MenuTerlaris item = data.get(i);
            View itemView = getLayoutInflater().inflate(R.layout.item_menu_terlaris, containerTerlaris, false);
            TextView textNama = itemView.findViewById(R.id.tv_nama_menu);
            TextView textQty = itemView.findViewById(R.id.tv_qty_terjual);

            textNama.setText(item.namaMenu);
            textQty.setText(item.totalQty + " terjual");

            containerTerlaris.addView(itemView);

            if (i < data.size() - 1) {
                View divider = new View(getContext());
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                divider.setLayoutParams(params);
                divider.setBackgroundColor(Color.parseColor("#E2E2E0"));
                containerTerlaris.addView(divider);
            }
        }
    }

    private void setupMenuTerlaris() {
        // Fungsi ini sekarang digantikan oleh updateMenuTerlarisUI yang dipanggil dari observer
    }

    private String CurrencyUtilformat(int number) {
        NumberFormat localeFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        String result = localeFormat.format(number).replaceAll(",00", "");
        // Jika format bawaan kurang pas dengan "Rp 2.450.000", kita bisa manual replace
        return result.replace("Rp", "Rp ");
    }
}
