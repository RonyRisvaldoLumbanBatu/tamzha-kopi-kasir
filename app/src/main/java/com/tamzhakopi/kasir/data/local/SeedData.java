package com.tamzhakopi.kasir.data.local;

import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.data.local.entity.Menu;

import java.util.ArrayList;
import java.util.List;

/**
 * Data seed Tamzha Kopi (menu & bahan baku) — diisi otomatis saat database pertama dibuat.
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

    /**
     * Bahan baku Tamzha Kopi beserta harga beli. Stok awal 0 (diisi lewat "Beli bahan").
     * Bahan yang dibeli per kg dicatat per gram agar takaran resep natural;
     * sisanya mengikuti satuan kemasan asli.
     */
    public static List<Bahan> bahanTamzhaKopi() {
        List<Bahan> list = new ArrayList<>();

        // ===== Per gram (dibeli per kg) =====
        list.add(new Bahan("Bubuk Kopi Arabica", "gr", 0, 240));
        list.add(new Bahan("Bubuk Kopi Blend", "gr", 0, 177));
        list.add(new Bahan("Gula", "gr", 0, 20));
        list.add(new Bahan("Bubuk Lemon Tea", "gr", 0, 75));
        list.add(new Bahan("Bubuk Leci", "gr", 0, 75));

        // ===== Per kemasan =====
        list.add(new Bahan("Creamer", "pcs", 0, 50000));
        list.add(new Bahan("UHT", "pcs", 0, 20000));
        list.add(new Bahan("Gula Aren", "pcs", 0, 75000));
        list.add(new Bahan("Susu Kental Manis", "pcs", 0, 75000));
        list.add(new Bahan("Bubuk Matcha", "pcs", 0, 430000));
        list.add(new Bahan("Bubuk Taro", "pcs", 0, 270000));
        list.add(new Bahan("Red Velvet", "pcs", 0, 80000));
        list.add(new Bahan("Bubuk Coklat", "pcs", 0, 2500));
        list.add(new Bahan("Cup", "pcs", 0, 1000));
        list.add(new Bahan("Pipet", "bungkus", 0, 18000));
        list.add(new Bahan("Plastik", "bungkus", 0, 16000));
        list.add(new Bahan("Air", "galon", 0, 5000));

        // ===== Sirup (1 baris dokumen → per rasa) =====
        list.add(new Bahan("Sirup Pandan", "botol", 0, 100000));
        list.add(new Bahan("Sirup Butterscotch", "botol", 0, 100000));
        list.add(new Bahan("Sirup Vanilla Latte", "botol", 0, 100000));
        list.add(new Bahan("Sirup Caramel", "botol", 0, 100000));
        list.add(new Bahan("Sirup Manggo", "botol", 0, 100000));

        return list;
    }
}
