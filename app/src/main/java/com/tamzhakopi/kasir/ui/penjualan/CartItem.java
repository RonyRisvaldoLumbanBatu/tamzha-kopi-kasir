package com.tamzhakopi.kasir.ui.penjualan;

import com.tamzhakopi.kasir.data.local.entity.Menu;

import java.io.Serializable;

public class CartItem implements Serializable {
    private final Menu menu;
    private int qty;

    public CartItem(Menu menu, int qty) {
        this.menu = menu;
        this.qty = qty;
    }

    public Menu getMenu() {
        return menu;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public void addQty(int count) {
        this.qty += count;
    }

    public int getSubtotal() {
        return menu.hargaJual * qty;
    }
}
