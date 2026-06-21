package com.tamzhakopi.kasir.ui.penjualan;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;

import java.util.ArrayList;
import java.util.List;

public class PenjualanViewModel extends AndroidViewModel {
    private final TamzhaRepository repository;
    private final MutableLiveData<List<ItemTransaksi>> keranjang = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Integer> totalHarga = new MutableLiveData<>(0);

    public PenjualanViewModel(@NonNull Application application) {
        super(application);
        repository = new TamzhaRepository(application);
    }

    public LiveData<List<ItemTransaksi>> getKeranjang() {
        return keranjang;
    }

    public LiveData<Integer> getTotalHarga() {
        return totalHarga;
    }

    public void tambahItem(Menu menu) {
        List<ItemTransaksi> current = keranjang.getValue();
        if (current == null) current = new ArrayList<>();

        boolean found = false;
        for (ItemTransaksi item : current) {
            if (item.menuId == menu.id) {
                item.qty++;
                item.subtotal = item.hargaSatuan * item.qty;
                found = true;
                break;
            }
        }

        if (!found) {
            current.add(new ItemTransaksi(0, menu.id, menu.nama, menu.hargaJual, 1));
        }

        keranjang.setValue(current);
        hitungTotal();
    }

    private void hitungTotal() {
        int total = 0;
        List<ItemTransaksi> current = keranjang.getValue();
        if (current != null) {
            for (ItemTransaksi item : current) {
                total += item.subtotal;
            }
        }
        totalHarga.setValue(total);
    }

    public void selesaikanTransaksi(int bayar) {
        List<ItemTransaksi> items = keranjang.getValue();
        Integer total = totalHarga.getValue();

        if (items != null && !items.isEmpty() && total != null) {
            Transaksi transaksi = new Transaksi(System.currentTimeMillis(), total, bayar, bayar - total);
            repository.simpanTransaksi(transaksi, items);
            
            // Reset keranjang setelah sukses
            keranjang.setValue(new ArrayList<>());
            totalHarga.setValue(0);
        }
    }
}
