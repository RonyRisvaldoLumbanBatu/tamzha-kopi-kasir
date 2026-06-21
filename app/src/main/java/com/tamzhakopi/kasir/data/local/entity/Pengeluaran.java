package com.tamzhakopi.kasir.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entity Pengeluaran — uang keluar. Lihat PRD §4 & §5 poin 3.
 * Jika jenis = BELI_BAHAN dan bahanId terisi, stok bahan ditambah jumlahBahan
 * (dilakukan dalam satu DB-transaction di repository).
 */
@Entity(
        tableName = "pengeluaran",
        foreignKeys = {
                @ForeignKey(entity = Bahan.class, parentColumns = "id",
                        childColumns = "bahanId", onDelete = ForeignKey.SET_NULL)
        },
        indices = { @Index("bahanId") }
)
public class Pengeluaran {

    public static final String JENIS_BELI_BAHAN = "BELI_BAHAN";
    public static final String JENIS_LAINNYA = "LAINNYA";

    @PrimaryKey(autoGenerate = true)
    public long id;

    /** Waktu pengeluaran (epoch millis). */
    public long tanggal;

    /** BELI_BAHAN | LAINNYA */
    @NonNull
    public String jenis = JENIS_LAINNYA;

    @NonNull
    public String keterangan = "";

    /** Total biaya (rupiah). */
    public int jumlah;

    /** Diisi bila jenis = BELI_BAHAN. */
    @Nullable
    public Long bahanId;

    /** Jumlah stok yang ditambahkan ke bahan terkait. */
    @Nullable
    public Double jumlahBahan;

    public Pengeluaran() { }
}
