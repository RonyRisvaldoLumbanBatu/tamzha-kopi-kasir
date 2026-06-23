package com.tamzhakopi.kasir.ui.penjualan;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.AppDatabase;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Layar 6 — Penjualan. Logic untuk cari, filter kategori, dan keranjang belanja.
 */
public class PenjualanFragment extends Fragment {

    private MenuAdapter adapter;
    private List<Menu> fullMenuList = new ArrayList<>();
    private final Map<Long, Integer> cart = new HashMap<>();

    private String currentSearchQuery = "";
    private String selectedKategori = "SEMUA";

    private TextView tvItemCount, tvTotalPrice;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_penjualan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRecyclerView(view);
        setupSearch(view);
        setupCategories(view);
        observeData();
    }

    private void initViews(View view) {
        tvItemCount = view.findViewById(R.id.tv_item_count);
        tvTotalPrice = view.findViewById(R.id.tv_total_price);
        updateSummary();

        View btnBayar = view.findViewById(R.id.btn_bayar);
        btnBayar.setOnClickListener(v -> {
            if (!cart.isEmpty()) {
                Navigation.findNavController(v).navigate(R.id.action_penjualan_to_pembayaran);
            }
        });
    }

    private void setupRecyclerView(View view) {
        RecyclerView rvMenu = view.findViewById(R.id.rv_menu);
        adapter = new MenuAdapter(menu -> {
            // Logic klik menu: tambah ke keranjang (Simple toggle/increment)
            long id = menu.id;
            if (cart.containsKey(id)) {
                cart.remove(id); // Untuk demo ini kita pakai toggle pilih/tidak
            } else {
                cart.put(id, 1);
            }
            adapter.updateCart(cart);
            updateSummary();
        });
        rvMenu.setAdapter(adapter);
    }

    private void setupSearch(View view) {
        EditText etSearch = view.findViewById(R.id.et_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().toLowerCase().trim();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCategories(View view) {
        ChipGroup chipGroup = view.findViewById(R.id.chip_group_categories);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;

            int id = checkedIds.get(0);
            if (id == R.id.chip_semua) selectedKategori = "SEMUA";
            else if (id == R.id.chip_coffee) selectedKategori = Menu.KATEGORI_COFFEE;
            else if (id == R.id.chip_non_coffee) selectedKategori = Menu.KATEGORI_NON_COFFEE;
            else if (id == R.id.chip_tea) selectedKategori = Menu.KATEGORI_TEA;

            applyFilter();
        });
    }

    private void observeData() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        
        // Use an executor to check count and seed to avoid blocking main thread initially
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (db.menuDao().count() == 0) {
                db.menuDao().insertAll(com.tamzhakopi.kasir.data.local.SeedData.menuTamzhaKopi());
            }
        });

        db.menuDao().getAll().observe(getViewLifecycleOwner(), menus -> {
            if (menus != null) {
                this.fullMenuList = menus;
                applyFilter();
                updateSummary();
            }
        });
    }

    private void applyFilter() {
        List<Menu> filteredList = new ArrayList<>();
        for (Menu m : fullMenuList) {
            boolean matchesSearch = m.nama.toLowerCase().contains(currentSearchQuery);
            boolean matchesKategori = selectedKategori.equals("SEMUA") || m.kategori.equals(selectedKategori);

            if (matchesSearch && matchesKategori) {
                filteredList.add(m);
            }
        }
        adapter.submitList(filteredList);
    }

    private void updateSummary() {
        int totalItem = 0;
        int totalPrice = 0;

        for (Menu m : fullMenuList) {
            Integer qty = cart.get(m.id);
            if (qty != null) {
                totalItem += qty;
                totalPrice += (m.hargaJual * qty);
            }
        }

        tvItemCount.setText(getString(R.string.format_item_dipesan, totalItem));
        tvTotalPrice.setText(CurrencyUtil.format(totalPrice));
    }
}
