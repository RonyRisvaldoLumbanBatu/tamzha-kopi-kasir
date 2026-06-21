package com.tamzhakopi.kasir.data.local;

import com.tamzhakopi.kasir.data.local.entity.Menu;

import java.util.ArrayList;
import java.util.List;

/**
 * Data seed menu Tamzha Kopi — diisi otomatis saat database pertama dibuat.
 * Lihat PRD §7. Harga dalam rupiah (tanpa desimal).
 */
public final class SeedData {

    private SeedData() { }

    public static List<Menu> menuTamzhaKopi() {
        List<Menu> list = new ArrayList<>();

        // ===== COFFEE =====
        list.add(new Menu("Americano", 8000, Menu.KATEGORI_COFFEE));
        list.add(new Menu("Latte Tamzha", 9000, Menu.KATEGORI_COFFEE));
        list.add(new Menu("Kopi Susu", 10000, Menu.KATEGORI_COFFEE));
        list.add(new Menu("Gula Aren Blend", 10000, Menu.KATEGORI_COFFEE));
        list.add(new Menu("Gula Aren Full Arabica", 11000, Menu.KATEGORI_COFFEE));
        list.add(new Menu("Sanger", 11000, Menu.KATEGORI_COFFEE));
        list.add(new Menu("Kopi Pandan", 11000, Menu.KATEGORI_COFFEE));
        list.add(new Menu("Vanilla Latte", 13000, Menu.KATEGORI_COFFEE));
        list.add(new Menu("Butterscotch", 13000, Menu.KATEGORI_COFFEE));
        list.add(new Menu("Caramel", 13000, Menu.KATEGORI_COFFEE));

        // ===== NON COFFEE =====
        list.add(new Menu("Coklat", 11000, Menu.KATEGORI_NON_COFFEE));
        list.add(new Menu("Matcha", 13000, Menu.KATEGORI_NON_COFFEE));
        list.add(new Menu("Taro", 13000, Menu.KATEGORI_NON_COFFEE));
        list.add(new Menu("Red Velvet", 13000, Menu.KATEGORI_NON_COFFEE));
        list.add(new Menu("Manggo Milk", 14000, Menu.KATEGORI_NON_COFFEE));

        // ===== TEA =====
        list.add(new Menu("Lemon Tea", 7000, Menu.KATEGORI_TEA));
        list.add(new Menu("Lychee Tea", 7000, Menu.KATEGORI_TEA));

        return list;
    }
}
