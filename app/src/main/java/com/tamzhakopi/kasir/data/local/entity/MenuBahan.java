package com.tamzhakopi.kasir.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entity MenuBahan — tabel resep (relasi many-to-many Menu ⇄ Bahan). Lihat PRD §4.
 * takaran = jumlah bahan untuk 1 porsi menu.
 */
@Entity(
        tableName = "menu_bahan",
        foreignKeys = {
                @ForeignKey(entity = Menu.class, parentColumns = "id",
                        childColumns = "menuId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Bahan.class, parentColumns = "id",
                        childColumns = "bahanId", onDelete = ForeignKey.CASCADE)
        },
        indices = { @Index("menuId"), @Index("bahanId") }
)
public class MenuBahan {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long menuId;

    public long bahanId;

    /** Jumlah bahan untuk 1 menu. */
    public double takaran;

    public MenuBahan() { }

    public MenuBahan(long menuId, long bahanId, double takaran) {
        this.menuId = menuId;
        this.bahanId = bahanId;
        this.takaran = takaran;
    }
}
