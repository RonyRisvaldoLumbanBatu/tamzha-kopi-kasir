package com.tamzhakopi.kasir.ui.struk;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.dantsu.escposprinter.EscPosPrinter;
import com.dantsu.escposprinter.connection.bluetooth.BluetoothConnection;
import com.dantsu.escposprinter.connection.bluetooth.BluetoothPrintersConnections;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.AppDatabase;
import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;
import com.tamzhakopi.kasir.databinding.FragmentStrukBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;
import com.tamzhakopi.kasir.util.DateUtil;
import com.tamzhakopi.kasir.util.PrinterEscPos;

import java.util.ArrayList;
import java.util.List;

/**
 * Layar 8 — Struk. Preview struk (total/tunai/kembalian), tombol Cetak (thermal) & Bagikan.
 * Lihat PRD §10 & milestone M9.
 */
public class StrukFragment extends Fragment {

    private FragmentStrukBinding binding;
    private long transaksiId = -1;
    private Transaksi loadedTransaksi;
    private List<ItemTransaksi> loadedItems;
    private BluetoothConnection[] pairedDevices = new BluetoothConnection[0];

    private final String[] BLE_PERMISSIONS = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S 
            ? new String[]{Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN}
            : new String[0];

    private final ActivityResultLauncher<String[]> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                boolean allGranted = true;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Boolean connectGranted = result.get(Manifest.permission.BLUETOOTH_CONNECT);
                    allGranted = (connectGranted != null && connectGranted);
                }
                if (allGranted) {
                    loadBluetoothPrinters();
                } else {
                    binding.tvPrinterStatus.setText("Izin Bluetooth Connect ditolak. Silakan aktifkan di Pengaturan.");
                    Toast.makeText(getContext(), "Izin Bluetooth dibutuhkan untuk mencetak.", Toast.LENGTH_LONG).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStrukBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Load Arguments
        if (getArguments() != null) {
            transaksiId = getArguments().getLong("transaksiId", -1);
        }

        loadTransaksiData();

        // Setup Bluetooth
        binding.btnRefreshPrinters.setOnClickListener(v -> checkBluetoothAndLoadPrinters());
        checkBluetoothAndLoadPrinters();

        // Setup Print & Share Buttons
        binding.btnCetak.setOnClickListener(v -> printStruk());
        binding.btnBagikan.setOnClickListener(v -> shareStrukText());

        // Selesai (cetak struk opsional) -> kembali ke layar Penjualan
        binding.btnSelesai.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v)
                        .popBackStack(com.tamzhakopi.kasir.R.id.penjualanFragment, false));

        // Tombol kembali di header
        binding.btnBack.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v).navigateUp());
    }

    private void loadTransaksiData() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Transaksi transaksi = null;
            List<ItemTransaksi> items = null;

            if (transaksiId > 0) {
                transaksi = db.transaksiDao().getById(transaksiId);
                if (transaksi != null) {
                    items = db.itemTransaksiDao().getByTransaksi(transaksi.id);
                }
            }

            // Jika id tidak dikirim atau tidak ditemukan, muat transaksi terakhir
            if (transaksi == null) {
                transaksi = db.transaksiDao().getLatest();
                if (transaksi != null) {
                    items = db.itemTransaksiDao().getByTransaksi(transaksi.id);
                }
            }



            final Transaksi finalTransaksi = transaksi;
            final List<ItemTransaksi> finalItems = items;

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    loadedTransaksi = finalTransaksi;
                    loadedItems = finalItems;
                    displayStrukPreview();
                });
            }
        });
    }

    private void displayStrukPreview() {
        if (loadedTransaksi == null || loadedItems == null) {
            return;
        }

        binding.tvStrukAlamat.setText(PrinterEscPos.ALAMAT);
        binding.tvStrukDatetime.setText(DateUtil.formatTanggalJam(loadedTransaksi.tanggal));

        // Daftar item: "qty x nama" di kiri, subtotal di kanan.
        binding.containerItems.removeAllViews();
        for (ItemTransaksi item : loadedItems) {
            View row = getLayoutInflater().inflate(
                    R.layout.item_struk_baris, binding.containerItems, false);
            android.widget.TextView nama = row.findViewById(R.id.tv_item_nama);
            android.widget.TextView harga = row.findViewById(R.id.tv_item_harga);
            nama.setText(item.qty + "x " + item.namaMenu);
            harga.setText(CurrencyUtil.format(item.subtotal));
            binding.containerItems.addView(row);
        }

        binding.tvStrukTotal.setText(CurrencyUtil.format(loadedTransaksi.total));
        binding.tvStrukTunai.setText(CurrencyUtil.format(loadedTransaksi.bayar));
        binding.tvStrukKembalian.setText(CurrencyUtil.format(loadedTransaksi.kembalian));
    }

    private void checkBluetoothAndLoadPrinters() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            boolean hasConnect = ContextCompat.checkSelfPermission(requireContext(), 
                    Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
            if (!hasConnect) {
                requestPermissionLauncher.launch(BLE_PERMISSIONS);
                return;
            }
        }

        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null) {
            binding.tvPrinterStatus.setText("Perangkat ini tidak mendukung Bluetooth.");
            return;
        }
        if (!adapter.isEnabled()) {
            binding.tvPrinterStatus.setText("Bluetooth nonaktif. Silakan aktifkan Bluetooth.");
            return;
        }

        loadBluetoothPrinters();
    }

    private void loadBluetoothPrinters() {
        try {
            BluetoothPrintersConnections printers = new BluetoothPrintersConnections();
            pairedDevices = printers.getList();

            if (pairedDevices == null || pairedDevices.length == 0) {
                binding.tvPrinterStatus.setText("Tidak ada printer Bluetooth yang terpasang (paired).");
                ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_spinner_item, new String[]{"Tidak ada printer"});
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinnerPrinters.setAdapter(adapter);
                return;
            }

            String[] names = new String[pairedDevices.length];
            for (int i = 0; i < pairedDevices.length; i++) {
                BluetoothConnection dev = pairedDevices[i];
                try {
                    names[i] = dev.getDevice().getName() + " (" + dev.getDevice().getAddress() + ")";
                } catch (SecurityException e) {
                    names[i] = "Printer Bluetooth (" + dev.getDevice().getAddress() + ")";
                }
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerPrinters.setAdapter(adapter);

            binding.tvPrinterStatus.setText("Ditemukan " + pairedDevices.length + " printer terpasang.");
        } catch (Exception e) {
            binding.tvPrinterStatus.setText("Gagal memuat printer: " + e.getMessage());
        }
    }

    private void printStruk() {
        if (loadedTransaksi == null || loadedItems == null) {
            Toast.makeText(getContext(), "Transaksi belum dimuat.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pairedDevices == null || pairedDevices.length == 0) {
            Toast.makeText(getContext(), "Tidak ada printer Bluetooth terpasang.", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPosition = binding.spinnerPrinters.getSelectedItemPosition();
        if (selectedPosition < 0 || selectedPosition >= pairedDevices.length) {
            Toast.makeText(getContext(), "Pilih printer Bluetooth terlebih dahulu.", Toast.LENGTH_SHORT).show();
            return;
        }

        BluetoothConnection connection = pairedDevices[selectedPosition];
        binding.tvPrinterStatus.setText("Mencetak...");

        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                // DPI = 203, Lebar kertas printer = 48mm (untuk printer 58mm), 32 karakter per baris
                EscPosPrinter printer = new EscPosPrinter(connection, 203, 48f, 32);
                String formattedText = PrinterEscPos.susunStruk(loadedTransaksi, loadedItems);
                printer.printFormattedText(formattedText);
                printer.disconnectPrinter();

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        binding.tvPrinterStatus.setText("Struk berhasil dicetak.");
                        Toast.makeText(getContext(), "Struk berhasil dicetak", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        binding.tvPrinterStatus.setText("Gagal mencetak: " + e.getMessage());
                        Toast.makeText(getContext(), "Gagal mencetak: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            }
        });
    }

    private void shareStrukText() {
        if (loadedTransaksi == null || loadedItems == null) {
            Toast.makeText(getContext(), "Transaksi belum dimuat.", Toast.LENGTH_SHORT).show();
            return;
        }

        String escPosText = PrinterEscPos.susunStruk(loadedTransaksi, loadedItems);
        String previewText = PrinterEscPos.formatUntukPreview(escPosText);

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Struk " + PrinterEscPos.NAMA_TOKO);
        shareIntent.putExtra(Intent.EXTRA_TEXT, previewText);
        startActivity(Intent.createChooser(shareIntent, "Bagikan Struk via"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
