package com.tamzhakopi.kasir.ui.kelola.pengeluaran;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.material.button.MaterialButton;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.data.local.entity.Pengeluaran;
import com.tamzhakopi.kasir.databinding.FragmentPengeluaranBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;
import com.tamzhakopi.kasir.util.DateUtil;
import com.tamzhakopi.kasir.viewmodel.PengeluaranViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Layar 13 — Catat Pengeluaran. Jenis, pilih bahan, jumlah, biaya, tanggal.
 * Bila BELI_BAHAN → tambah stok bahan terkait (satu DB-transaction, lihat
 * {@link com.tamzhakopi.kasir.data.repository.TamzhaRepository#catatPengeluaran}).
 * Lihat PRD §5 poin 3 & milestone M4.
 */
public class PengeluaranFragment extends Fragment {

    private FragmentPengeluaranBinding binding;
    private PengeluaranViewModel viewModel;

    /** Daftar bahan terbaru dari database, untuk diisi ke dropdown. */
    private List<Bahan> daftarBahan = new ArrayList<>();
    /** Bahan yang sedang dipilih user di dropdown (null bila belum pilih). */
    private Bahan bahanTerpilih;
    /** BELI_BAHAN | LAINNYA — default sesuai desain (lihat screenshot). */
    private String jenisTerpilih = Pengeluaran.JENIS_BELI_BAHAN;
    private final Calendar tanggalTerpilih = Calendar.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        binding = FragmentPengeluaranBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PengeluaranViewModel.class);

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        binding.btnBeliBahan.setOnClickListener(v -> pilihJenis(Pengeluaran.JENIS_BELI_BAHAN));
        binding.btnLainnya.setOnClickListener(v -> pilihJenis(Pengeluaran.JENIS_LAINNYA));
        binding.btnSimpan.setOnClickListener(v -> simpan());

        setupBahanDropdown();
        setupTanggal();
        setupFormatBiaya();
        setupListenerJumlah();

        pilihJenis(jenisTerpilih);
    }

    // ===== Toggle "Beli bahan" / "Lainnya" =====

    private void pilihJenis(String jenis) {
        jenisTerpilih = jenis;
        boolean isBeliBahan = Pengeluaran.JENIS_BELI_BAHAN.equals(jenis);

        setGayaToggle(binding.btnBeliBahan, isBeliBahan);
        setGayaToggle(binding.btnLainnya, !isBeliBahan);

        binding.containerBahan.setVisibility(isBeliBahan ? View.VISIBLE : View.GONE);
        binding.containerJumlah.setVisibility(isBeliBahan ? View.VISIBLE : View.GONE);
        binding.containerKeterangan.setVisibility(isBeliBahan ? View.GONE : View.VISIBLE);

        updateInfoStok();
    }

    /** Tombol aktif: latar merah-muda + teks merah. Nonaktif: putih + teks abu. */
    private void setGayaToggle(MaterialButton button, boolean aktif) {
        int warnaLatar = aktif ? R.color.tamzha_red_tint : R.color.white;
        int warnaTeks = aktif ? R.color.tamzha_red : R.color.tamzha_text_secondary;
        button.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), warnaLatar));
        button.setTextColor(ContextCompat.getColor(requireContext(), warnaTeks));
    }

    // ===== Dropdown "Bahan yang dibeli" =====

    private void setupBahanDropdown() {
        viewModel.getDaftarBahan().observe(getViewLifecycleOwner(), bahanList -> {
            daftarBahan = bahanList != null ? bahanList : new ArrayList<>();

            List<String> namaBahan = new ArrayList<>();
            for (Bahan bahan : daftarBahan) {
                namaBahan.add(bahan.nama);
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_list_item_1, namaBahan);
            binding.inputBahan.setAdapter(adapter);
        });

        binding.inputBahan.setOnItemClickListener((parent, v, position, id) -> {
            bahanTerpilih = daftarBahan.get(position);
            binding.boxJumlah.setSuffixText(bahanTerpilih.satuan);
            binding.boxBahan.setError(null);
            updateInfoStok();
        });
    }

    // ===== Tanggal =====

    private void setupTanggal() {
        binding.inputTanggal.setText(DateUtil.formatTanggal(tanggalTerpilih.getTimeInMillis()));

        View.OnClickListener bukaKalender = v -> {
            DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                    (datePicker, tahun, bulan, tanggal) -> {
                        tanggalTerpilih.set(tahun, bulan, tanggal);
                        binding.inputTanggal.setText(DateUtil.formatTanggal(tanggalTerpilih.getTimeInMillis()));
                    },
                    tanggalTerpilih.get(Calendar.YEAR),
                    tanggalTerpilih.get(Calendar.MONTH),
                    tanggalTerpilih.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        };

        binding.inputTanggal.setOnClickListener(bukaKalender);
        binding.boxTanggal.setEndIconOnClickListener(bukaKalender);
    }

    // ===== Format input "Total biaya" jadi Rp 45.000 otomatis =====

    private void setupFormatBiaya() {
        binding.inputBiaya.addTextChangedListener(new TextWatcher() {
            private boolean sedangFormat = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                if (sedangFormat) return;
                sedangFormat = true;
                int angka = CurrencyUtil.parse(s.toString());
                String hasil = angka > 0 ? CurrencyUtil.formatAngka(angka) : "";
                binding.inputBiaya.setText(hasil);
                binding.inputBiaya.setSelection(hasil.length());
                sedangFormat = false;
            }
        });
    }

    private void setupListenerJumlah() {
        binding.inputJumlah.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                updateInfoStok();
            }
        });
    }

    // ===== Kotak info "Stok ... bertambah ..." =====

    private void updateInfoStok() {
        boolean isBeliBahan = Pengeluaran.JENIS_BELI_BAHAN.equals(jenisTerpilih);
        double jumlah = parseJumlah(teksDari(binding.inputJumlah));

        if (isBeliBahan && bahanTerpilih != null && jumlah > 0) {
            binding.infoStok.setVisibility(View.VISIBLE);
            binding.infoStok.setText(getString(R.string.info_stok_bertambah,
                    bahanTerpilih.nama, formatJumlah(jumlah), bahanTerpilih.satuan));
        } else {
            binding.infoStok.setVisibility(View.GONE);
        }
    }

    // ===== Simpan =====

    private void simpan() {
        int biaya = CurrencyUtil.parse(teksDari(binding.inputBiaya));
        if (biaya <= 0) {
            binding.boxBiaya.setError(getString(R.string.error_biaya_kosong));
            return;
        }
        binding.boxBiaya.setError(null);

        Pengeluaran pengeluaran = new Pengeluaran();
        pengeluaran.tanggal = tanggalTerpilih.getTimeInMillis();
        pengeluaran.jenis = jenisTerpilih;
        pengeluaran.jumlah = biaya;

        if (Pengeluaran.JENIS_BELI_BAHAN.equals(jenisTerpilih)) {
            if (bahanTerpilih == null) {
                binding.boxBahan.setError(getString(R.string.error_pilih_bahan));
                return;
            }
            binding.boxBahan.setError(null);

            double jumlahBahan = parseJumlah(teksDari(binding.inputJumlah));
            if (jumlahBahan <= 0) {
                binding.boxJumlah.setError(getString(R.string.error_jumlah_kosong));
                return;
            }
            binding.boxJumlah.setError(null);

            pengeluaran.bahanId = bahanTerpilih.id;
            pengeluaran.jumlahBahan = jumlahBahan;
            pengeluaran.keterangan = "Beli " + bahanTerpilih.nama;
        } else {
            String keterangan = teksDari(binding.inputKeterangan).trim();
            if (keterangan.isEmpty()) {
                binding.boxKeterangan.setError(getString(R.string.error_keterangan_kosong));
                return;
            }
            binding.boxKeterangan.setError(null);
            pengeluaran.keterangan = keterangan;
        }

        viewModel.simpanPengeluaran(pengeluaran);
        Toast.makeText(requireContext(), R.string.pesan_pengeluaran_tersimpan, Toast.LENGTH_SHORT).show();
        Navigation.findNavController(binding.getRoot()).navigateUp();
    }

    // ===== Util kecil =====

    private String teksDari(android.widget.EditText editText) {
        return editText.getText() != null ? editText.getText().toString() : "";
    }

    private double parseJumlah(String teks) {
        if (teks == null || teks.trim().isEmpty()) return 0;
        try {
            return Double.parseDouble(teks.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Hilangkan ".0" agar "500.0 gr" tampil sebagai "500 gr". */
    private String formatJumlah(double jumlah) {
        if (jumlah == Math.floor(jumlah)) {
            return String.valueOf((long) jumlah);
        }
        return String.valueOf(jumlah);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
