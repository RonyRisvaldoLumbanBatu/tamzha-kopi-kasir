package com.tamzhakopi.kasir.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entity ItemTransaksi — baris item dalam satu transaksi. Lihat PRD §4 & §5 poin 1.
 * namaMenu & hargaSatuan disimpan sebagai SNAPSHOT saat transaksi dibuat,
 * sehingga laporan lama tidak berubah meski menu diubah kemudian.
 */
@Entity(
        tableName = "item_transaksi",
        foreignKeys = {
                @ForeignKey(entity = Transaksi.class, parentColumns = "id",
                        childColumns = "transaksiId", onDelete = ForeignKey.CASCADE)
        },
        indices = { @Index("transaksiId"), @Index("menuId") }
)
public class ItemTransaksi {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long transaksiId;

    public long menuId;

    /** Snapshot nama menu saat transaksi. */
    @NonNull
    public String namaMenu = "";

    /** Snapshot harga saat transaksi (rupiah). */
    public int hargaSatuan;

    public int qty;

    /** subtotal = hargaSatuan × qty. */
    public int subtotal;

    public ItemTransaksi() { }

    public ItemTransaksi(long transaksiId, long menuId, @NonNull String namaMenu,
                         int hargaSatuan, int qty) {
        this.transaksiId = transaksiId;
        this.menuId = menuId;
        this.namaMenu = namaMenu;
        this.hargaSatuan = hargaSatuan;
        this.qty = qty;
        this.subtotal = hargaSatuan * qty;
    }
}
