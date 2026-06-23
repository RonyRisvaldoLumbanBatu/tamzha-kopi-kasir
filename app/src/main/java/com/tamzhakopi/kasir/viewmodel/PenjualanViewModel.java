package com.tamzhakopi.kasir.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;
import com.tamzhakopi.kasir.ui.penjualan.CartItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PenjualanViewModel extends AndroidViewModel {

    private final TamzhaRepository repository;

    private final MutableLiveData<List<CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Integer> totalHarga = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> totalQty = new MutableLiveData<>(0);

    private final MutableLiveData<Integer> bayar = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> kembalian = new MutableLiveData<>(0);

    private final MutableLiveData<String> searchKeyword = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedKategori = new MutableLiveData<>("ALL");

    // Hold last saved transaction state to preview on StrukFragment
    private final MutableLiveData<Transaksi> lastSavedTransaksi = new MutableLiveData<>(null);
    private final MutableLiveData<List<ItemTransaksi>> lastSavedItems = new MutableLiveData<>(new ArrayList<>());

    public PenjualanViewModel(@NonNull Application application) {
        super(application);
        repository = new TamzhaRepository(application);
    }

    public LiveData<List<Menu>> getFilteredMenu() {
        // Query menus from DB based on category
        return Transformations.switchMap(selectedKategori, kategori -> {
            if ("ALL".equals(kategori)) {
                return repository.getMenu();
            } else {
                return repository.getMenuByKategori(kategori);
            }
        });
    }

    public LiveData<List<CartItem>> getCartItems() {
        return cartItems;
    }

    public LiveData<Integer> getTotalHarga() {
        return totalHarga;
    }

    public LiveData<Integer> getTotalQty() {
        return totalQty;
    }

    public MutableLiveData<Integer> getBayar() {
        return bayar;
    }

    public MutableLiveData<Integer> getKembalian() {
        return kembalian;
    }

    public MutableLiveData<String> getSearchKeyword() {
        return searchKeyword;
    }

    public MutableLiveData<String> getSelectedKategori() {
        return selectedKategori;
    }

    public LiveData<Transaksi> getLastSavedTransaksi() {
        return lastSavedTransaksi;
    }

    public LiveData<List<ItemTransaksi>> getLastSavedItems() {
        return lastSavedItems;
    }

    public void tambahKeKeranjang(Menu menu) {
        List<CartItem> current = cartItems.getValue();
        if (current == null) current = new ArrayList<>();

        boolean found = false;
        for (CartItem item : current) {
            if (item.getMenu().id == menu.id) {
                item.addQty(1);
                found = true;
                break;
            }
        }

        if (!found) {
            current.add(new CartItem(menu, 1));
        }

        cartItems.setValue(current);
        hitungRingkasan();
    }

    public void kurangiDariKeranjang(Menu menu) {
        List<CartItem> current = cartItems.getValue();
        if (current == null) return;

        for (int i = 0; i < current.size(); i++) {
            CartItem item = current.get(i);
            if (item.getMenu().id == menu.id) {
                if (item.getQty() > 1) {
                    item.addQty(-1);
                } else {
                    current.remove(i);
                }
                break;
            }
        }

        cartItems.setValue(current);
        hitungRingkasan();
    }

    public void hapusDariKeranjang(Menu menu) {
        List<CartItem> current = cartItems.getValue();
        if (current == null) return;

        for (int i = 0; i < current.size(); i++) {
            if (current.get(i).getMenu().id == menu.id) {
                current.remove(i);
                break;
            }
        }

        cartItems.setValue(current);
        hitungRingkasan();
    }

    public void clearCart() {
        cartItems.setValue(new ArrayList<>());
        bayar.setValue(0);
        kembalian.setValue(0);
        hitungRingkasan();
    }

    private void hitungRingkasan() {
        List<CartItem> current = cartItems.getValue();
        int totalH = 0;
        int totalQ = 0;
        if (current != null) {
            for (CartItem item : current) {
                totalH += item.getSubtotal();
                totalQ += item.getQty();
            }
        }
        totalHarga.setValue(totalH);
        totalQty.setValue(totalQ);

        // Update change calculation
        Integer cash = bayar.getValue();
        if (cash != null) {
            kembalian.setValue(Math.max(0, cash - totalH));
        }
    }

    public void setBayarAmount(int amount) {
        bayar.setValue(amount);
        Integer total = totalHarga.getValue();
        int totalInt = (total != null) ? total : 0;
        kembalian.setValue(Math.max(0, amount - totalInt));
    }

    public boolean prosesTransaksi() {
        List<CartItem> items = cartItems.getValue();
        Integer total = totalHarga.getValue();
        Integer paid = bayar.getValue();
        Integer change = kembalian.getValue();

        if (items == null || items.isEmpty() || total == null || paid == null || paid < total) {
            return false;
        }

        // Build Transaksi entity
        Transaksi transaksi = new Transaksi();
        transaksi.tanggal = System.currentTimeMillis();
        transaksi.total = total;
        transaksi.bayar = paid;
        transaksi.kembalian = (change != null) ? change : (paid - total);

        // Build ItemTransaksi entities
        List<ItemTransaksi> dbItems = new ArrayList<>();
        for (CartItem item : items) {
            ItemTransaksi it = new ItemTransaksi();
            it.menuId = item.getMenu().id;
            it.namaMenu = item.getMenu().nama;
            it.hargaSatuan = item.getMenu().hargaJual;
            it.qty = item.getQty();
            it.subtotal = item.getSubtotal();
            dbItems.add(it);
        }

        repository.simpanTransaksi(transaksi, dbItems);

        // Update last saved state for receipt view
        lastSavedTransaksi.setValue(transaksi);
        lastSavedItems.setValue(dbItems);

        return true;
    }
}
