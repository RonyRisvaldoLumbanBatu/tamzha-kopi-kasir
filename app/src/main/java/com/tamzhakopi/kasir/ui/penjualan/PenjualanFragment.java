package com.tamzhakopi.kasir.ui.penjualan;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.databinding.FragmentPenjualanBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;
import com.tamzhakopi.kasir.viewmodel.PenjualanViewModel;

import java.util.ArrayList;
import java.util.List;

public class PenjualanFragment extends Fragment {

    private FragmentPenjualanBinding binding;
    private PenjualanViewModel viewModel;
    private MenuAdapter menuAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPenjualanBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Activity-scoped ViewModel to share cart and transaction totals
        viewModel = new ViewModelProvider(requireActivity()).get(PenjualanViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupCategories();
        setupCartSummary();
        observeViewModel();
    }

    private void setupRecyclerView() {
        menuAdapter = new MenuAdapter(menu -> viewModel.tambahKeKeranjang(menu));
        binding.rvMenu.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvMenu.setAdapter(menuAdapter);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.getSearchKeyword().setValue(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCategories() {
        binding.btnCatAll.setOnClickListener(v -> selectCategory("ALL"));
        binding.btnCatCoffee.setOnClickListener(v -> selectCategory(Menu.KATEGORI_COFFEE));
        binding.btnCatNonCoffee.setOnClickListener(v -> selectCategory(Menu.KATEGORI_NON_COFFEE));
        binding.btnCatTea.setOnClickListener(v -> selectCategory(Menu.KATEGORI_TEA));

        // Initial highlights
        selectCategory(viewModel.getSelectedKategori().getValue());
    }

    private void selectCategory(String category) {
        viewModel.getSelectedKategori().setValue(category);
        updateCategoryButtonsUI(category);
    }

    private void updateCategoryButtonsUI(String activeCategory) {
        highlightButton(binding.btnCatAll, "ALL".equals(activeCategory));
        highlightButton(binding.btnCatCoffee, Menu.KATEGORI_COFFEE.equals(activeCategory));
        highlightButton(binding.btnCatNonCoffee, Menu.KATEGORI_NON_COFFEE.equals(activeCategory));
        highlightButton(binding.btnCatTea, Menu.KATEGORI_TEA.equals(activeCategory));
    }

    private void highlightButton(MaterialButton button, boolean isSelected) {
        if (isSelected) {
            button.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.tamzha_red));
            button.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            button.setIconTint(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.white)));
        } else {
            button.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.tamzha_red_tint));
            button.setTextColor(ContextCompat.getColor(requireContext(), R.color.tamzha_red));
            button.setIconTint(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.tamzha_red)));
        }
    }

    private void setupCartSummary() {
        binding.cardCartSummary.setOnClickListener(v -> showCartDetailsDialog());
        binding.btnBayar.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_penjualan_to_pembayaran);
        });
    }

    private void observeViewModel() {
        viewModel.getFilteredMenu().observe(getViewLifecycleOwner(), this::filterAndDisplayMenus);
        viewModel.getSearchKeyword().observe(getViewLifecycleOwner(), keyword -> 
                filterAndDisplayMenus(viewModel.getFilteredMenu().getValue(), keyword));

        // Cart updates
        viewModel.getTotalQty().observe(getViewLifecycleOwner(), qty -> {
            if (qty > 0) {
                binding.cardCartSummary.setVisibility(View.VISIBLE);
                tvCartTotalPanel(qty);
            } else {
                binding.cardCartSummary.setVisibility(View.GONE);
            }
        });

        viewModel.getTotalHarga().observe(getViewLifecycleOwner(), total -> {
            binding.tvCartTotalHarga.setText(CurrencyUtil.format(total));
        });
    }

    private void tvCartTotalPanel(int qty) {
        binding.tvCartTotalQty.setText(qty + " item terpilih");
    }

    private void filterAndDisplayMenus(List<Menu> menus) {
        filterAndDisplayMenus(menus, viewModel.getSearchKeyword().getValue());
    }

    private void filterAndDisplayMenus(List<Menu> menus, String query) {
        if (menus == null) return;
        
        List<Menu> filtered = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            filtered.addAll(menus);
        } else {
            String lowerQuery = query.toLowerCase().trim();
            for (Menu menu : menus) {
                if (menu.nama.toLowerCase().contains(lowerQuery)) {
                    filtered.add(menu);
                }
            }
        }

        menuAdapter.setMenuList(filtered);
        binding.layoutEmptyMenu.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showCartDetailsDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cart_bottom_sheet, null);
        dialog.setContentView(view);

        RecyclerView rvCart = view.findViewById(R.id.rv_cart_items);
        rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));

        CartAdapter cartAdapter = new CartAdapter(new CartAdapter.OnCartQuantityChangeListener() {
            @Override
            public void onPlusClick(CartItem item) {
                viewModel.tambahKeKeranjang(item.getMenu());
            }

            @Override
            public void onMinusClick(CartItem item) {
                viewModel.kurangiDariKeranjang(item.getMenu());
            }
        });

        rvCart.setAdapter(cartAdapter);

        // Keep cart list in sync with LiveData
        viewModel.getCartItems().observe(getViewLifecycleOwner(), items -> {
            cartAdapter.setCartItems(items);
            if (items.isEmpty()) {
                dialog.dismiss();
            }
        });

        // Set up Checkout/Bayar button inside dialog
        MaterialButton btnCheck = view.findViewById(R.id.btn_dialog_bayar);
        viewModel.getTotalHarga().observe(getViewLifecycleOwner(), total -> {
            btnCheck.setText("Bayar · " + CurrencyUtil.format(total));
        });
        btnCheck.setOnClickListener(v -> {
            dialog.dismiss();
            Navigation.findNavController(binding.getRoot()).navigate(R.id.action_penjualan_to_pembayaran);
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
