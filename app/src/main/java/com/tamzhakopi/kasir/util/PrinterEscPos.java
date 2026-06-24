package com.tamzhakopi.kasir.util;

import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;

import java.util.List;

/**
 * Cetak struk ke printer thermal Bluetooth memakai perintah ESC/POS. Lihat PRD §10 & M9.
 *
 * Implementasi disarankan memakai library DantSu/ESCPOS-ThermalPrinter-Android
 * (sudah ada di dependency). Tangani izin BLUETOOTH_CONNECT untuk Android 12+.
 *
 * Format struk: nama toko, alamat, tanggal/jam, daftar item (nama, qty, subtotal),
 * total, tunai, kembalian, ucapan terima kasih.
 */
public final class PrinterEscPos {

    private PrinterEscPos() { }

    public static final String NAMA_TOKO = "TAMZHA KOPI";
    /** Alamat toko di struk. TODO: ganti dengan alamat asli Tamzha Kopi. */
    public static final String ALAMAT = "Jl. Merdeka No. 12";

    /**
     * Susun teks struk siap cetak (format ESC/POS DantSu memakai tag seperti
     * [C], [L], [R], &lt;b&gt;...&lt;/b&gt;). Implementasi penuh di M9.
     *
     * TODO (M9):
     *  - Koneksi BluetoothConnection (printer terpilih).
     *  - EscPosPrinter.printFormattedText(susunStruk(...)).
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

