package com.tamzhakopi.kasir.ui.pembayaran;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;
import com.tamzhakopi.kasir.ui.penjualan.KeranjangViewModel;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Layar 7 — Pembayaran. Total, input uang diterima, tombol cepat, kembalian.
 * Selesai → simpan transaksi (DB-transaction) → Struk. Lihat PRD §5 & milestone M2.
 */
public class PembayaranFragment extends Fragment {

    private KeranjangViewModel keranjangViewModel;
    private TamzhaRepository repository;

    private TextView tvTotalTagihan;
    private EditText etUangDiterima;
    private TextView tvKembalian;
    private View btnSelesai;

    private int totalTagihan = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pembayaran, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        keranjangViewModel = new ViewModelProvider(requireActivity()).get(KeranjangViewModel.class);
        repository = new TamzhaRepository(requireContext());

        totalTagihan = keranjangViewModel.getTotal();

        initViews(view);
        setupListeners(view);
        updatePaymentDetails();
    }

    private void initViews(View view) {
        tvTotalTagihan = view.findViewById(R.id.tv_total_tagihan);
        etUangDiterima = view.findViewById(R.id.et_uang_diterima);
        tvKembalian = view.findViewById(R.id.tv_kembalian);
        btnSelesai = view.findViewById(R.id.btn_selesai);

        tvTotalTagihan.setText(CurrencyUtil.format(totalTagihan));
    }

    private void setupListeners(View view) {
        // Back Button
        View btnBack = view.findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        }

        // Input Text Watcher
        etUangDiterima.addTextChangedListener(new TextWatcher() {
            private String current = "";

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().equals(current)) {
                    etUangDiterima.removeTextChangedListener(this);

                    String cleanString = s.toString().replaceAll("[^0-9]", "");
                    if (!cleanString.isEmpty()) {
                        long parsed = Long.parseLong(cleanString);
                        String formatted = CurrencyUtil.formatAngka(parsed);
                        current = formatted;
                        etUangDiterima.setText(formatted);
                        etUangDiterima.setSelection(formatted.length());
                    } else {
                        current = "";
                        etUangDiterima.setText("");
                    }

                    updatePaymentDetails();
                    etUangDiterima.addTextChangedListener(this);
                }
            }
        });

        // Quick Cash Buttons
        view.findViewById(R.id.btn_uang_pas).setOnClickListener(v -> {
            etUangDiterima.setText(String.valueOf(totalTagihan));
        });

        view.findViewById(R.id.btn_quick_50).setOnClickListener(v -> {
            etUangDiterima.setText("50000");
        });

        view.findViewById(R.id.btn_quick_100).setOnClickListener(v -> {
            etUangDiterima.setText("100000");
        });

        // Selesai Button
        btnSelesai.setOnClickListener(v -> {
            int bayar = CurrencyUtil.parse(etUangDiterima.getText().toString());
            if (bayar < totalTagihan) {
                Toast.makeText(requireContext(), "Uang diterima kurang!", Toast.LENGTH_SHORT).show();
                return;
            }

            int kembalian = bayar - totalTagihan;
            long tanggal = System.currentTimeMillis();

            // Save to database
            Transaksi transaksi = new Transaksi(tanggal, totalTagihan, bayar, kembalian);
            List<ItemTransaksi> items = new ArrayList<>();
            if (keranjangViewModel.getKeranjang().getValue() != null) {
                for (ItemTransaksi item : keranjangViewModel.getKeranjang().getValue()) {
                    items.add(new ItemTransaksi(0, item.menuId, item.namaMenu, item.hargaSatuan, item.qty));
                }
            }
            repository.simpanTransaksi(transaksi, items);
            keranjangViewModel.kosongkan(); // keranjang dikosongkan setelah transaksi tersimpan

            // Pass to Struk screen
            Bundle args = new Bundle();
            args.putLong("tanggal", tanggal);
            args.putInt("bayar", bayar);
            args.putInt("kembalian", kembalian);

            Navigation.findNavController(v).navigate(R.id.action_pembayaran_to_struk, args);
        });
    }

    private void updatePaymentDetails() {
        int bayar = CurrencyUtil.parse(etUangDiterima.getText().toString());
        int kembalian = bayar - totalTagihan;

        if (bayar < totalTagihan) {
            tvKembalian.setText(CurrencyUtil.format(0));
            tvKembalian.setTextColor(Color.parseColor("#A32D2D")); // Danger red
            btnSelesai.setEnabled(false);
            btnSelesai.setAlpha(0.5f);
        } else {
            tvKembalian.setText(CurrencyUtil.format(kembalian));
            tvKembalian.setTextColor(Color.parseColor("#3B6D11")); // Success green
            btnSelesai.setEnabled(true);
            btnSelesai.setAlpha(1.0f);
        }
    }
}
