package com.tamzhakopi.kasir.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.ResepDetail;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Unit test perhitungan kasir (PRD §9 — total, kembalian, HPP).
 */
public class KasirCalcTest {

    @Test
    public void subtotal_hargaKaliQty() {
        assertEquals(30000, KasirCalc.subtotal(10000, 3));
        assertEquals(0, KasirCalc.subtotal(10000, 0));
        assertEquals(7000, KasirCalc.subtotal(7000, 1));
    }

    @Test
    public void total_jumlahSemuaSubtotal() {
        List<ItemTransaksi> keranjang = Arrays.asList(
                new ItemTransaksi(0, 1, "Kopi Susu", 10000, 2),   // 20.000
                new ItemTransaksi(0, 2, "Americano", 8000, 1),    //  8.000
                new ItemTransaksi(0, 3, "Matcha", 13000, 1)       // 13.000
        );
        assertEquals(41000, KasirCalc.total(keranjang));
    }

    @Test
    public void total_keranjangKosongAtauNull_nol() {
        assertEquals(0, KasirCalc.total(new ArrayList<>()));
        assertEquals(0, KasirCalc.total(null));
    }

    @Test
    public void kembalian_bayarMinusTotal() {
        assertEquals(17000, KasirCalc.kembalian(50000, 33000));
        assertEquals(0, KasirCalc.kembalian(33000, 33000)); // uang pas
    }

    @Test
    public void bayarCukup_validasiBayarLebihBesarSamaDenganTotal() {
        assertTrue(KasirCalc.bayarCukup(50000, 33000));
        assertTrue(KasirCalc.bayarCukup(33000, 33000));
        assertFalse(KasirCalc.bayarCukup(20000, 33000));
    }

    @Test
    public void hpp_jumlahTakaranKaliHargaBeli() {
        // Kopi bubuk 15 gr × Rp 90 = 1.350 ; Gula aren 12 ml × Rp 25 = 300 ; Susu 50 ml × Rp 32 = 1.600
        List<ResepDetail> resep = Arrays.asList(
                resep(15, 90),
                resep(12, 25),
                resep(50, 32)
        );
        assertEquals(3250, KasirCalc.hpp(resep));
    }

    @Test
    public void hpp_resepKosong_nol() {
        assertEquals(0, KasirCalc.hpp(new ArrayList<>()));
        assertEquals(0, KasirCalc.hpp(null));
    }

    private static ResepDetail resep(double takaran, int hargaBeli) {
        ResepDetail r = new ResepDetail();
        r.takaran = takaran;
        r.hargaBeliBahan = hargaBeli;
        return r;
    }
}
