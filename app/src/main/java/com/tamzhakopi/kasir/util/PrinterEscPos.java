package com.tamzhakopi.kasir.util;

import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;

import java.util.List;

/**
 * Penyusun teks struk format ESC/POS (dipakai untuk cetak thermal & preview).
 * Lihat PRD §10.
 */
public final class PrinterEscPos {

    private PrinterEscPos() { }

    public static final String NAMA_TOKO = "TAMZHA KOPI";
    /** Alamat toko di struk. */
    public static final String ALAMAT = "Jl. Snakma Perumahan Griya Mutiara 1 Blok aa16";

    /**
     * Susun teks struk siap cetak. Memakai tag ESC/POS DantSu:
     * {@code [C]} tengah, {@code [L]} kiri, {@code [R]} kanan, {@code <b>}..{@code </b>} tebal.
     */
    public static String susunStruk(Transaksi transaksi, List<ItemTransaksi> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("[C]<b>").append(NAMA_TOKO).append("</b>\n");
        sb.append("[C]").append(ALAMAT).append('\n');
        sb.append("[C]").append(DateUtil.formatTanggalJam(transaksi.tanggal)).append('\n');
        sb.append("[L]\n");
        for (ItemTransaksi item : items) {
            sb.append("[L]").append(item.namaMenu).append(" x").append(item.qty)
              .append("[R]").append(CurrencyUtil.format(item.subtotal)).append('\n');
        }
        sb.append("[L]\n");
        sb.append("[L]<b>TOTAL</b>[R]<b>").append(CurrencyUtil.format(transaksi.total)).append("</b>\n");
        sb.append("[L]Tunai[R]").append(CurrencyUtil.format(transaksi.bayar)).append('\n');
        sb.append("[L]Kembali[R]").append(CurrencyUtil.format(transaksi.kembalian)).append('\n');
        sb.append("[C]\n[C]Terima kasih :)\n");
        return sb.toString();
    }

    /**
     * Mengubah template ESC/POS menjadi format teks monospaced 32 karakter
     * agar bisa ditampilkan sebagai preview struk di layar HP.
     */
    public static String formatUntukPreview(String strukText) {
        if (strukText == null) return "";
        String[] lines = strukText.split("\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            // Hapus tag HTML bold
            String cleanLine = line.replaceAll("(?i)<b>", "").replaceAll("(?i)</b>", "");
            if (cleanLine.startsWith("[C]")) {
                String text = cleanLine.substring(3).trim();
                int padding = (32 - text.length()) / 2;
                if (padding > 0) {
                    for (int i = 0; i < padding; i++) {
                        sb.append(' ');
                    }
                }
                sb.append(text).append("\n");
            } else if (cleanLine.contains("[R]")) {
                int idx = cleanLine.indexOf("[R]");
                String left = cleanLine.substring(0, idx).replace("[L]", "").trim();
                String right = cleanLine.substring(idx + 3).trim();
                int spaceCount = 32 - left.length() - right.length();
                sb.append(left);
                if (spaceCount > 0) {
                    for (int i = 0; i < spaceCount; i++) {
                        sb.append(' ');
                    }
                }
                sb.append(right).append("\n");
            } else {
                String text = cleanLine.replace("[L]", "").trim();
                sb.append(text).append("\n");
            }
        }
        return sb.toString();
    }
}

