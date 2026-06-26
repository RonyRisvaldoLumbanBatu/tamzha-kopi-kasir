package com.tamzhakopi.kasir.ui.riwayat;

import com.tamzhakopi.kasir.data.local.entity.Pengeluaran;
import com.tamzhakopi.kasir.data.local.entity.TransaksiWithCount;

/** Satu baris di layar Riwayat — bisa berupa pemasukan (penjualan) atau pengeluaran. */
public class RiwayatItem {

    public final long id;
    public final long tanggal;
    /** Nominal selalu positif; tanda +/− ditentukan oleh {@link #pengeluaran}. */
    public final int jumlah;
    public final boolean pengeluaran;
    public final String judul;
    public final String subjudul;

    private RiwayatItem(long id, long tanggal, int jumlah, boolean pengeluaran,
                        String judul, String subjudul) {
        this.id = id;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.pengeluaran = pengeluaran;
        this.judul = judul;
        this.subjudul = subjudul;
    }

    public static RiwayatItem dariPenjualan(TransaksiWithCount t) {
        return new RiwayatItem(t.id, t.tanggal, t.total, false,
                "Penjualan", t.totalItems + " item");
    }

    public static RiwayatItem dariPengeluaran(Pengeluaran p) {
        boolean beliBahan = Pengeluaran.JENIS_BELI_BAHAN.equals(p.jenis);
        String judul = (p.keterangan == null || p.keterangan.trim().isEmpty())
                ? (beliBahan ? "Pembelian bahan" : "Pengeluaran")
                : p.keterangan.trim();
        String subjudul = beliBahan ? "Beli bahan" : "Lainnya";
        return new RiwayatItem(p.id, p.tanggal, p.jumlah, true, judul, subjudul);
    }
}
