package com.tamzhakopi.kasir.ui.penjualan;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.util.KasirCalc;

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
        List<ItemTransaksi> current = cloneCurrentList();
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
            ItemTransaksi newItem = new ItemTransaksi(0, menu.id, menu.nama, menu.hargaJual, 1);
            current.add(newItem);
        }
        keranjang.setValue(current);
    }

    public void kurangiItem(Menu menu) {
        List<ItemTransaksi> current = cloneCurrentList();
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
        List<ItemTransaksi> current = cloneCurrentList();
        for (int i = 0; i < current.size(); i++) {
            ItemTransaksi item = current.get(i);
            if (item.menuId == menu.id) {
                current.remove(i);
                break;
            }
        }
        keranjang.setValue(current);
    }

    public void tambahQty(long menuId) {
        List<ItemTransaksi> current = cloneCurrentList();
        for (ItemTransaksi item : current) {
            if (item.menuId == menuId) {
                item.qty++;
                item.subtotal = item.hargaSatuan * item.qty;
                break;
            }
        }
        keranjang.setValue(current);
    }

    public void kurangiQty(long menuId) {
        List<ItemTransaksi> current = cloneCurrentList();
        for (int i = 0; i < current.size(); i++) {
            ItemTransaksi item = current.get(i);
            if (item.menuId == menuId) {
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

    private List<ItemTransaksi> cloneCurrentList() {
        List<ItemTransaksi> current = new ArrayList<>();
        List<ItemTransaksi> original = keranjang.getValue();
        if (original != null) {
            for (ItemTransaksi item : original) {
                ItemTransaksi clone = new ItemTransaksi(item.transaksiId, item.menuId, item.namaMenu, item.hargaSatuan, item.qty);
                clone.id = item.id;
                current.add(clone);
            }
        }
        return current;
    }

    public int getTotal() {
        return KasirCalc.total(keranjang.getValue());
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
