package com.tamzhakopi.kasir.ui.kelola.menu;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.data.local.entity.MenuBahan;
import com.tamzhakopi.kasir.databinding.DialogAddEditMenuBinding;
import com.tamzhakopi.kasir.databinding.FragmentKelolaMenuBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;
import com.tamzhakopi.kasir.viewmodel.KelolaMenuViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KelolaMenuFragment extends Fragment {

    private FragmentKelolaMenuBinding binding;
    private KelolaMenuViewModel viewModel;
    private KelolaMenuAdapter menuAdapter;

    private List<Bahan> listBahanGlobal = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentKelolaMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(KelolaMenuViewModel.class);

        setupRecyclerView();
        setupFAB();
        observeViewModel();
    }

    private void setupRecyclerView() {
        menuAdapter = new KelolaMenuAdapter(this::showAddEditMenuDialog);
        binding.rvKelolaMenu.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvKelolaMenu.setAdapter(menuAdapter);
    }

    private void setupFAB() {
        binding.fabAddMenu.setOnClickListener(v -> showAddEditMenuDialog(null));
    }

    private void observeViewModel() {
        viewModel.getAllMenu().observe(getViewLifecycleOwner(), menus -> {
            menuAdapter.setMenuList(menus);
        });

        viewModel.getAllBahan().observe(getViewLifecycleOwner(), bahans -> {
            if (bahans != null) {
                listBahanGlobal = bahans;
            }
        });
    }

    private void showAddEditMenuDialog(@Nullable Menu menu) {
        // Create custom layout dialog with view binding
        DialogAddEditMenuBinding dialogBinding = DialogAddEditMenuBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogBinding.getRoot())
                .create();

        // 1. Setup Kategori Spinner
        String[] kategoriOpsi = {Menu.KATEGORI_COFFEE, Menu.KATEGORI_NON_COFFEE, Menu.KATEGORI_TEA};
        String[] kategoriTeks = {"Kopi (COFFEE)", "Non Kopi (NON_COFFEE)", "Teh (TEA)"};
        ArrayAdapter<String> katAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, kategoriTeks);
        katAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerKategori.setAdapter(katAdapter);

        // 2. Setup Bahan Spinner
        List<String> labelBahan = new ArrayList<>();
        for (Bahan b : listBahanGlobal) {
            labelBahan.add(b.nama + " (" + b.satuan + ")");
        }
        ArrayAdapter<String> bahanSpinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, labelBahan);
        bahanSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerBahan.setAdapter(bahanSpinnerAdapter);

        // 3. Setup Recipe Recycler
        List<RecipeIngredientAdapter.RecipeRow> resepBaris = new ArrayList<>();
        RecipeIngredientAdapter resepAdapter = new RecipeIngredientAdapter(row -> {
            resepBaris.remove(row);
            dialogBinding.rvResepBahan.getAdapter().notifyDataSetChanged();
            updateEstimatedHpp(dialogBinding, resepBaris);
        });
        dialogBinding.rvResepBahan.setLayoutManager(new LinearLayoutManager(requireContext()));
        dialogBinding.rvResepBahan.setAdapter(resepAdapter);
        resepAdapter.setRows(resepBaris);

        // 4. Populate values if editing
        if (menu != null) {
            dialogBinding.tvDialogTitle.setText("Edit Menu");
            dialogBinding.etMenuNama.setText(menu.nama);
            dialogBinding.etMenuHarga.setText(String.valueOf(menu.hargaJual));
            dialogBinding.btnDeleteMenu.setVisibility(View.VISIBLE);

            // Match Kategori
            for (int i = 0; i < kategoriOpsi.length; i++) {
                if (kategoriOpsi[i].equals(menu.kategori)) {
                    dialogBinding.spinnerKategori.setSelection(i);
                    break;
                }
            }

            // Load Existing Recipe from database
            viewModel.getResepForMenu(menu.id).observe(getViewLifecycleOwner(), rows -> {
                if (rows != null && resepBaris.isEmpty()) { // Load only once to avoid overriding additions
                    // Build map of ingredients for fast lookup
                    Map<Long, Bahan> bahanMap = new HashMap<>();
                    for (Bahan b : listBahanGlobal) {
                        bahanMap.put(b.id, b);
                    }
                    for (MenuBahan mb : rows) {
                        Bahan b = bahanMap.get(mb.bahanId);
                        if (b != null) {
                            resepBaris.add(new RecipeIngredientAdapter.RecipeRow(
                                    mb.id, mb.bahanId, b.nama, b.satuan, mb.takaran, b.hargaBeli));
                        }
                    }
                    resepAdapter.notifyDataSetChanged();
                    updateEstimatedHpp(dialogBinding, resepBaris);
                }
            });
        }

        // 5. Button Add Ingredient to recipe composition list
        dialogBinding.btnTambahResep.setOnClickListener(v -> {
            int selectedBahanIndex = dialogBinding.spinnerBahan.getSelectedItemPosition();
            if (selectedBahanIndex < 0 || listBahanGlobal.isEmpty()) {
                Toast.makeText(requireContext(), "Pilih bahan terlebih dahulu!", Toast.LENGTH_SHORT).show();
                return;
            }

            String takaranStr = dialogBinding.etTakaranBahan.getText().toString();
            if (takaranStr.isEmpty()) {
                Toast.makeText(requireContext(), "Masukkan takaran!", Toast.LENGTH_SHORT).show();
                return;
            }

            double takaran;
            try {
                takaran = Double.parseDouble(takaranStr);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Takaran tidak valid!", Toast.LENGTH_SHORT).show();
                return;
            }

            Bahan bahan = listBahanGlobal.get(selectedBahanIndex);
            
            // Check if already in recipe list
            boolean alreadyExists = false;
            for (RecipeIngredientAdapter.RecipeRow row : resepBaris) {
                if (row.bahanId == bahan.id) {
                    row.takaran += takaran;
                    alreadyExists = true;
                    break;
                }
            }

            if (!alreadyExists) {
                resepBaris.add(new RecipeIngredientAdapter.RecipeRow(
                        0, bahan.id, bahan.nama, bahan.satuan, takaran, bahan.hargaBeli));
            }

            resepAdapter.notifyDataSetChanged();
            dialogBinding.etTakaranBahan.setText("");
            updateEstimatedHpp(dialogBinding, resepBaris);
        });

        // 6. Action buttons: Delete Menu
        dialogBinding.btnDeleteMenu.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Hapus Menu?")
                    .setMessage("Tindakan ini akan menghapus menu dan resepnya secara permanen.")
                    .setPositiveButton("Hapus", (d, which) -> {
                        viewModel.hapusMenu(menu);
                        dialog.dismiss();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

        // 7. Action buttons: Save Menu & Recipe
        dialogBinding.btnSaveMenu.setOnClickListener(v -> {
            String nama = dialogBinding.etMenuNama.getText().toString().trim();
            String hargaStr = dialogBinding.etMenuHarga.getText().toString().trim();

            if (nama.isEmpty()) {
                Toast.makeText(requireContext(), "Nama menu tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (hargaStr.isEmpty()) {
                Toast.makeText(requireContext(), "Harga jual tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                return;
            }

            int harga;
            try {
                harga = Integer.parseInt(hargaStr);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Harga jual tidak valid!", Toast.LENGTH_SHORT).show();
                return;
            }

            int catPos = dialogBinding.spinnerKategori.getSelectedItemPosition();
            String kategoriSelected = kategoriOpsi[catPos];

            Menu targetMenu = (menu == null) ? new Menu() : menu;
            targetMenu.nama = nama;
            targetMenu.hargaJual = harga;
            targetMenu.kategori = kategoriSelected;

            // Prepare list of MenuBahan resep entities to save
            List<MenuBahan> resepEntities = new ArrayList<>();
            for (RecipeIngredientAdapter.RecipeRow row : resepBaris) {
                MenuBahan mb = new MenuBahan();
                mb.id = row.id;
                mb.menuId = targetMenu.id;
                mb.bahanId = row.bahanId;
                mb.takaran = row.takaran;
                resepEntities.add(mb);
            }

            viewModel.simpanMenu(targetMenu, resepEntities);
            Toast.makeText(requireContext(), "Menu berhasil disimpan!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void updateEstimatedHpp(DialogAddEditMenuBinding binding, List<RecipeIngredientAdapter.RecipeRow> rows) {
        int totalHpp = 0;
        for (RecipeIngredientAdapter.RecipeRow r : rows) {
            totalHpp += r.getCost();
        }
        binding.tvEstimasiHpp.setText("Estimasi HPP: " + CurrencyUtil.format(totalHpp));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
