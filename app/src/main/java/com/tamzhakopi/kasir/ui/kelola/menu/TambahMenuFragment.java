package com.tamzhakopi.kasir.ui.kelola.menu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.AppDatabase;
import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.data.local.entity.MenuBahan;
import com.tamzhakopi.kasir.data.local.entity.ResepDetail;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.util.ArrayList;
import java.util.List;

public class TambahMenuFragment extends Fragment {

    private long menuId = -1L;
    private Menu existingMenu;
    private TamzhaRepository repository;
    private ResepAdapter adapter;
    
    private TextInputEditText etNamaMenu;
    private TextInputEditText etHargaJual;
    private AutoCompleteTextView actvKategori;
    private TextView tvTitle;
    private TextView tvEstimasiHpp;
    private MaterialButton btnSimpanMenu;
    private MaterialButton btnHapusMenu;

    private final List<ResepDetail> inMemoryResep = new ArrayList<>();
    private final List<Bahan> daftarBahan = new ArrayList<>();
    private boolean isFirstLoad = true;

    private static final String[] KATEGORI_DISPLAY = {"Coffee", "Non Coffee", "Tea"};
    private static final String[] KATEGORI_VALUES = {Menu.KATEGORI_COFFEE, Menu.KATEGORI_NON_COFFEE, Menu.KATEGORI_TEA};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tambah_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new TamzhaRepository(requireContext());

        // Baca arguments
        if (getArguments() != null) {
            menuId = getArguments().getLong("menuId", -1L);
        }

        // Initialize Views
        tvTitle = view.findViewById(R.id.tv_title);
        etNamaMenu = view.findViewById(R.id.et_nama_menu);
        etHargaJual = view.findViewById(R.id.et_harga_jual);
        actvKategori = view.findViewById(R.id.actv_kategori);
        tvEstimasiHpp = view.findViewById(R.id.tv_estimasi_hpp);
        btnSimpanMenu = view.findViewById(R.id.btn_simpan_menu);
        btnHapusMenu = view.findViewById(R.id.btn_hapus_menu);

        // Setup kembali
        view.findViewById(R.id.btn_kembali).setOnClickListener(v -> 
                Navigation.findNavController(v).navigateUp());

        // Setup Dropdown Kategori
        ArrayAdapter<String> kategoriAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, KATEGORI_DISPLAY);
        actvKategori.setAdapter(kategoriAdapter);
        actvKategori.setText(KATEGORI_DISPLAY[0], false); // default to Coffee

        // Setup RecyclerView Resep
        RecyclerView rvResep = view.findViewById(R.id.rv_resep);
        rvResep.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ResepAdapter(this::hapusBahanDariResep);
        rvResep.setAdapter(adapter);

        // Load daftar bahan baku untuk dropdown dialog resep
        repository.getBahan().observe(getViewLifecycleOwner(), list -> {
            if (list != null) {
                daftarBahan.clear();
                daftarBahan.addAll(list);
            }
        });

        // Setup tambah bahan click
        view.findViewById(R.id.btn_tambah_bahan_resep).setOnClickListener(v -> showDialogTambahBahanResep());

        // Edit Mode vs Add Mode
        if (menuId > 0) {
            tvTitle.setText("Edit menu");
            btnHapusMenu.setVisibility(View.VISIBLE);
            btnHapusMenu.setOnClickListener(this::showKonfirmasiHapusMenu);
            loadMenuData();
        } else {
            tvTitle.setText("Tambah menu");
            btnHapusMenu.setVisibility(View.GONE);
        }

        // Simpan Menu click
        btnSimpanMenu.setOnClickListener(this::simpanMenu);
    }

    private void loadMenuData() {
        // Load Menu Info secara background
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            existingMenu = db.menuDao().getById(menuId);
            if (existingMenu != null) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        etNamaMenu.setText(existingMenu.nama);
                        etHargaJual.setText(String.valueOf(existingMenu.hargaJual));
                        
                        // Set kategori dropdown selection
                        int index = 0;
                        for (int i = 0; i < KATEGORI_VALUES.length; i++) {
                            if (KATEGORI_VALUES[i].equals(existingMenu.kategori)) {
                                index = i;
                                break;
                            }
                        }
                        actvKategori.setText(KATEGORI_DISPLAY[index], false);
                    });
                }
            }
        });

        // Load Recipe Info
        repository.getResepDetailByMenu(menuId).observe(getViewLifecycleOwner(), list -> {
            if (isFirstLoad && list != null) {
                inMemoryResep.clear();
                inMemoryResep.addAll(list);
                adapter.setList(inMemoryResep);
                hitungDanUpdateHpp();
                isFirstLoad = false;
            }
        });
    }

    private void showDialogTambahBahanResep() {
        if (daftarBahan.isEmpty()) {
            Toast.makeText(requireContext(), "Harap tambahkan bahan baku terlebih dahulu di menu Kelola Bahan", Toast.LENGTH_LONG).show();
            return;
        }

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_tambah_resep_bahan, null);
        AutoCompleteTextView actvPilihBahan = dialogView.findViewById(R.id.actv_pilih_bahan);
        TextInputEditText etTakaran = dialogView.findViewById(R.id.et_takaran);
        TextView tvSatuan = dialogView.findViewById(R.id.tv_satuan_takaran);

        // Buat list nama bahan untuk dropdown
        List<String> namaBahanList = new ArrayList<>();
        for (Bahan b : daftarBahan) {
            namaBahanList.add(b.nama);
        }

        ArrayAdapter<String> bahanAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, namaBahanList);
        actvPilihBahan.setAdapter(bahanAdapter);
        
        // Pilihan default
        Bahan defaultBahan = daftarBahan.get(0);
        actvPilihBahan.setText(defaultBahan.nama, false);
        tvSatuan.setText(defaultBahan.satuan);

        final Bahan[] selectedBahan = { defaultBahan };

        actvPilihBahan.setOnItemClickListener((parent, view, position, id) -> {
            String selectedName = (String) parent.getItemAtPosition(position);
            for (Bahan b : daftarBahan) {
                if (b.nama.equals(selectedName)) {
                    selectedBahan[0] = b;
                    tvSatuan.setText(b.satuan);
                    break;
                }
            }
        });

        new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Tambah", (dialog, which) -> {
                    String takaranStr = etTakaran.getText() != null ? etTakaran.getText().toString().trim() : "";
                    if (takaranStr.isEmpty()) {
                        Toast.makeText(requireContext(), "Takaran tidak boleh kosong", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double takaran = Double.parseDouble(takaranStr);
                    if (takaran <= 0) {
                        Toast.makeText(requireContext(), "Takaran harus lebih besar dari 0", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    tambahAtauUpdateBahanResep(selectedBahan[0], takaran);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void tambahAtauUpdateBahanResep(Bahan bahan, double takaran) {
        boolean exists = false;
        for (ResepDetail rd : inMemoryResep) {
            if (rd.bahanId == bahan.id) {
                rd.takaran = takaran;
                exists = true;
                break;
            }
        }

        if (!exists) {
            ResepDetail item = new ResepDetail();
            item.menuId = menuId;
            item.bahanId = bahan.id;
            item.namaBahan = bahan.nama;
            item.satuanBahan = bahan.satuan;
            item.hargaBeliBahan = bahan.hargaBeli;
            item.takaran = takaran;
            inMemoryResep.add(item);
        }

        adapter.setList(inMemoryResep);
        hitungDanUpdateHpp();
    }

    private void hapusBahanDariResep(ResepDetail item, int position) {
        inMemoryResep.remove(position);
        adapter.setList(inMemoryResep);
        hitungDanUpdateHpp();
    }

    private void hitungDanUpdateHpp() {
        int totalHpp = 0;
        for (ResepDetail rd : inMemoryResep) {
            totalHpp += (int) (rd.takaran * rd.hargaBeliBahan);
        }
        tvEstimasiHpp.setText(CurrencyUtil.format(totalHpp));
    }

    private void simpanMenu(View view) {
        String nama = etNamaMenu.getText() != null ? etNamaMenu.getText().toString().trim() : "";
        String hargaStr = etHargaJual.getText() != null ? etHargaJual.getText().toString().trim() : "";
        String kategoriDisplay = actvKategori.getText().toString();

        if (nama.isEmpty()) {
            Snackbar.make(view, "Nama menu tidak boleh kosong", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (hargaStr.isEmpty()) {
            Snackbar.make(view, "Harga jual tidak boleh kosong", Snackbar.LENGTH_SHORT).show();
            return;
        }

        int hargaJual = Integer.parseInt(hargaStr);
        if (hargaJual <= 0) {
            Snackbar.make(view, "Harga jual harus lebih besar dari Rp 0", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (inMemoryResep.isEmpty()) {
            Snackbar.make(view, "Resep minimal harus memiliki 1 bahan baku", Snackbar.LENGTH_SHORT).show();
            return;
        }

        // Tentukan value kategori
        String kategoriValue = Menu.KATEGORI_COFFEE;
        for (int i = 0; i < KATEGORI_DISPLAY.length; i++) {
            if (KATEGORI_DISPLAY[i].equals(kategoriDisplay)) {
                kategoriValue = KATEGORI_VALUES[i];
                break;
            }
        }

        Menu menu = existingMenu != null ? existingMenu : new Menu();
        menu.nama = nama;
        menu.hargaJual = hargaJual;
        menu.kategori = kategoriValue;

        // Map ResepDetail ke MenuBahan
        List<MenuBahan> resepList = new ArrayList<>();
        for (ResepDetail rd : inMemoryResep) {
            MenuBahan mb = new MenuBahan();
            mb.menuId = menu.id;
            mb.bahanId = rd.bahanId;
            mb.takaran = rd.takaran;
            resepList.add(mb);
        }

        repository.simpanMenuDenganResep(menu, resepList);
        Toast.makeText(requireContext(), "Menu berhasil disimpan", Toast.LENGTH_SHORT).show();
        Navigation.findNavController(view).navigateUp();
    }

    private void showKonfirmasiHapusMenu(View view) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Hapus Menu?")
                .setMessage("Apakah Anda yakin ingin menghapus menu \"" + (existingMenu != null ? existingMenu.nama : "") + "\"? Tindakan ini tidak bisa dibatalkan.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    if (existingMenu != null) {
                        repository.hapusMenu(existingMenu);
                        Toast.makeText(requireContext(), "Menu berhasil dihapus", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(view).navigateUp();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
