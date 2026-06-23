package com.tamzhakopi.kasir.ui.struk;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.ui.penjualan.KeranjangViewModel;
import com.tamzhakopi.kasir.util.CurrencyUtil;
import com.tamzhakopi.kasir.util.DateUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Layar 8 — Struk. Preview struk (total/tunai/kembalian), tombol Cetak (thermal) & Bagikan.
 * Lihat PRD §10 & milestone M9.
 */
public class StrukFragment extends Fragment {

    private KeranjangViewModel keranjangViewModel;

    private TextView tvTanggalJam;
    private LinearLayout layoutItemsContainer;
    private TextView tvReceiptTotal;
    private TextView tvReceiptBayar;
    private TextView tvReceiptKembalian;

    private List<ItemTransaksi> cartItems = new ArrayList<>();
    private long tanggal = 0;
    private int bayar = 0;
    private int kembalian = 0;
    private int total = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_struk, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        keranjangViewModel = new ViewModelProvider(requireActivity()).get(KeranjangViewModel.class);

        // Read arguments passed from PembayaranFragment
        if (getArguments() != null) {
            tanggal = getArguments().getLong("tanggal", System.currentTimeMillis());
            bayar = getArguments().getInt("bayar", 0);
            kembalian = getArguments().getInt("kembalian", 0);
        } else {
            tanggal = System.currentTimeMillis();
        }

        total = keranjangViewModel.getTotal();
        if (keranjangViewModel.getKeranjang().getValue() != null) {
            cartItems = new ArrayList<>(keranjangViewModel.getKeranjang().getValue());
        }

        initViews(view);
        setupReceiptData();
        setupListeners(view);
        setupBackPressed();
    }

    private void initViews(View view) {
        tvTanggalJam = view.findViewById(R.id.tv_tanggal_jam);
        layoutItemsContainer = view.findViewById(R.id.layout_items_container);
        tvReceiptTotal = view.findViewById(R.id.tv_receipt_total);
        tvReceiptBayar = view.findViewById(R.id.tv_receipt_bayar);
        tvReceiptKembalian = view.findViewById(R.id.tv_receipt_kembalian);
    }

    private void setupReceiptData() {
        tvTanggalJam.setText(DateUtil.formatTanggalJam(tanggal));
        tvReceiptTotal.setText(CurrencyUtil.format(total));
        tvReceiptBayar.setText(CurrencyUtil.format(bayar));
        tvReceiptKembalian.setText(CurrencyUtil.format(kembalian));

        populateItems();
    }

    private void populateItems() {
        layoutItemsContainer.removeAllViews();
        for (ItemTransaksi item : cartItems) {
            // Container for this item block
            LinearLayout itemBlock = new LinearLayout(requireContext());
            itemBlock.setOrientation(LinearLayout.VERTICAL);
            itemBlock.setPadding(0, 4, 0, 8);

            // Item name
            TextView tvName = new TextView(requireContext());
            tvName.setText(item.namaMenu);
            tvName.setTextColor(Color.parseColor("#1A1A1A"));
            tvName.setTextSize(14);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);

            // Detail row (qty x price, and subtotal)
            LinearLayout rowDetail = new LinearLayout(requireContext());
            rowDetail.setOrientation(LinearLayout.HORIZONTAL);

            TextView tvQtyPrice = new TextView(requireContext());
            tvQtyPrice.setText(item.qty + " x " + CurrencyUtil.format(item.hargaSatuan));
            tvQtyPrice.setTextColor(Color.parseColor("#6B6B6B"));
            tvQtyPrice.setTextSize(13);

            TextView tvSubtotal = new TextView(requireContext());
            tvSubtotal.setText(CurrencyUtil.format(item.subtotal));
            tvSubtotal.setTextColor(Color.parseColor("#1A1A1A"));
            tvSubtotal.setTextSize(13);
            tvSubtotal.setGravity(android.view.Gravity.END);

            LinearLayout.LayoutParams lpQty = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            rowDetail.addView(tvQtyPrice, lpQty);
            rowDetail.addView(tvSubtotal);

            itemBlock.addView(tvName);
            itemBlock.addView(rowDetail);

            layoutItemsContainer.addView(itemBlock);
        }
    }

    private void setupListeners(View view) {
        // Cetak button
        view.findViewById(R.id.btn_cetak).setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Mencetak struk... (Printer thermal diimplementasikan pada M9)", Toast.LENGTH_LONG).show();
        });

        // Bagikan button
        view.findViewById(R.id.btn_bagikan).setOnClickListener(v -> shareReceipt());

        // Selesai button
        view.findViewById(R.id.btn_struk_selesai).setOnClickListener(v -> finishTransaction());
    }

    private void shareReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Tamzha Kopi ===\n");
        sb.append("WA: 0853-5864-3389\n");
        sb.append("IG: @tamzhakopi\n");
        sb.append(DateUtil.formatTanggalJam(tanggal)).append("\n");
        sb.append("----------------------------\n");
        for (ItemTransaksi item : cartItems) {
            sb.append(item.namaMenu).append("\n");
            sb.append(item.qty).append(" x ").append(CurrencyUtil.format(item.hargaSatuan))
                    .append("   ").append(CurrencyUtil.format(item.subtotal)).append("\n");
        }
        sb.append("----------------------------\n");
        sb.append("Total: ").append(CurrencyUtil.format(total)).append("\n");
        sb.append("Tunai: ").append(CurrencyUtil.format(bayar)).append("\n");
        sb.append("Kembalian: ").append(CurrencyUtil.format(kembalian)).append("\n");
        sb.append("----------------------------\n");
        sb.append("Terima Kasih!\nSilakan Datang Kembali\n");

        android.content.Intent sendIntent = new android.content.Intent();
        sendIntent.setAction(android.content.Intent.ACTION_SEND);
        sendIntent.putExtra(android.content.Intent.EXTRA_TEXT, sb.toString());
        sendIntent.setType("text/plain");

        android.content.Intent shareIntent = android.content.Intent.createChooser(sendIntent, null);
        startActivity(shareIntent);
    }

    private void finishTransaction() {
        keranjangViewModel.kosongkan();
        if (getView() != null) {
            Navigation.findNavController(getView()).popBackStack(R.id.penjualanFragment, false);
        }
    }

    private void setupBackPressed() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishTransaction();
            }
        });
    }
}
