package com.tamzhakopi.kasir.ui.penjualan;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.Menu;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared ViewModel (Activity-scoped) untuk membawa data keranjang
 * antara Penjualan, Pembayaran, dan Struk.
 */
public class KeranjangViewModel extends ViewModel {
    private final MutableLiveData<List<ItemTransaksi>> keranjang = new MutableLiveData<>(new ArrayList<>());

    public LiveData<List<ItemTransaksi>> getKeranjang() {
        return keranjang;
    }

    public void tambahItem(Menu menu) {
        List<ItemTransaksi> current = new ArrayList<>(keranjang.getValue() != null ? keranjang.getValue() : new ArrayList<>());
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
            // transaksiId is 0 initially, will be updated during DB transaction insert
            ItemTransaksi newItem = new ItemTransaksi(0, menu.id, menu.nama, menu.hargaJual, 1);
            current.add(newItem);
        }
        keranjang.setValue(current);
    }

    public void kurangiItem(Menu menu) {
        List<ItemTransaksi> current = new ArrayList<>(keranjang.getValue() != null ? keranjang.getValue() : new ArrayList<>());
        for (int i = 0; i < current.size(); i++) {
            ItemTransaksi item = current.get(i);
            if (item.menuId == menu.id) {
                item.qty--;
                if (item.qty <= 0) {
                    current.remove(i);
                } else {
                    item.subtotal = item.hargaSatuan * item.qty;
                }
                break;
            }
        }
        keranjang.setValue(current);
    }

    public void hapusItem(Menu menu) {
        List<ItemTransaksi> current = new ArrayList<>(keranjang.getValue() != null ? keranjang.getValue() : new ArrayList<>());
        for (int i = 0; i < current.size(); i++) {
            ItemTransaksi item = current.get(i);
            if (item.menuId == menu.id) {
                current.remove(i);
                break;
            }
        }
        keranjang.setValue(current);
    }

    public int getTotal() {
        List<ItemTransaksi> current = keranjang.getValue();
        if (current == null) return 0;
        int total = 0;
        for (ItemTransaksi item : current) {
            total += item.subtotal;
        }
        return total;
    }

    public int getItemCount() {
        List<ItemTransaksi> current = keranjang.getValue();
        if (current == null) return 0;
        int count = 0;
        for (ItemTransaksi item : current) {
            count += item.qty;
        }
        return count;
    }

    public void kosongkan() {
        keranjang.setValue(new ArrayList<>());
    }
}
