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
}
