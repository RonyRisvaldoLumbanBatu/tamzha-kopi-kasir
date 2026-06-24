package com.tamzhakopi.kasir.util;

import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.ResepDetail;

import java.util.List;

/**
 * Perhitungan inti kasir (murni, tanpa Android) agar mudah di-unit-test.
 * Lihat PRD §5: total, kembalian, dan HPP.
 */
public final class KasirCalc {

    private KasirCalc() { }

    /** Subtotal satu item = hargaSatuan × qty. */
    public static int subtotal(int hargaSatuan, int qty) {
        return hargaSatuan * qty;
    }

    /** Total belanja = Σ subtotal seluruh item keranjang. */
    public static int total(List<ItemTransaksi> items) {
        int total = 0;
        if (items != null) {
            for (ItemTransaksi item : items) {
                total += item.subtotal;
            }
        }
        return total;
    }

    /** Kembalian = bayar − total (PRD §5 poin 5). */
    public static int kembalian(int bayar, int total) {
        return bayar - total;
    }

    /** Validasi pembayaran: uang diterima harus ≥ total. */
    public static boolean bayarCukup(int bayar, int total) {
        return bayar >= total;
    }

    /** HPP / modal per menu = Σ (takaran × hargaBeli bahan). PRD §5 poin 4. */
    public static int hpp(List<ResepDetail> resep) {
        double hpp = 0;
        if (resep != null) {
            for (ResepDetail r : resep) {
                hpp += r.takaran * r.hargaBeliBahan;
            }
        }
        return (int) hpp;
    }
}
