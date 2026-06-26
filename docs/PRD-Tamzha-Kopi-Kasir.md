# PRD — Aplikasi Kasir Tamzha Kopi (Android)

> Product Requirements Document untuk dikerjakan di Claude Code.
> Tujuan: membangun aplikasi kasir (POS) Android berbasis Java untuk Tamzha Kopi, offline-first, dengan pencatatan penjualan, manajemen menu & bahan, laporan keuangan + export Excel, dan onboarding.
>
> **Desain referensi (Figma, 14 layar, interaktif):** https://www.figma.com/design/fV1GxX6lO0DRrneuVhrRK0

---

## 1. Ringkasan Produk

Aplikasi kasir untuk warung kopi **Tamzha Kopi**. Dipakai oleh **pemilik toko** (satu peran) untuk mencatat penjualan tunai, mengelola menu beserta resepnya, memantau stok bahan baku, mencatat pengeluaran, dan melihat ringkasan keuangan yang bisa diexport ke Excel.

- **Platform:** Android (Java)
- **Prinsip:** Offline-first — seluruh data tersimpan lokal di perangkat (Room/SQLite)
- **Pembayaran:** Tunai saja (MVP)
- **Peran:** Tunggal (pemilik toko), tanpa login berbasis peran

---

## 2. Teknologi & Arsitektur

- **Bahasa:** Java
- **IDE/Build:** Android Studio, Gradle
- **minSdk:** 24 (Android 7.0) — **targetSdk:** terbaru
- **Database:** Room (SQLite), offline-first
- **Arsitektur:** MVVM (View → ViewModel → Repository → DAO), dengan `LiveData`
- **UI:** XML layout + Material Components 3, satu `Activity` + Fragment + Navigation Component, `BottomNavigationView`
- **Chart (Dashboard):** MPAndroidChart
- **Cetak struk:** ESC/POS via Bluetooth (mis. library `DantSu/ESCPOS-ThermalPrinter-Android`)
- **Export keuangan:** CSV (paling sederhana, langsung dibuka Excel) sebagai default; opsional `.xlsx` via Apache POI (`poi-ooxml`) atau `fastexcel`
- **Version control:** Git + GitHub (Issues & Projects untuk pembagian tugas tim)

---

## 3. Brand & Aset

- **Nama:** Tamzha Kopi
- **Warna utama (aksen):** Merah `#D81E26`
- **Aksen tint:** `#FBE7E8` (background chip/toggle aktif)
- **Sukses/masuk:** `#3B6D11` · **Bahaya/keluar:** `#A32D2D` · **Export Excel:** `#1E7B43`
- **Netral:** teks `#1A1A1A`, sekunder `#6B6B6B`, garis `#E2E2E0`, surface `#F5F3EF`
- **Kontak:** WA 0853-5864-3389 · IG @tamzhakopi · TikTok @tamzhakopi_
- Logo: ikon biji kopi (sementara placeholder; ganti dengan logo asli saat tersedia)

---

## 4. Model Data (Room)

Enam entity utama.

### Menu
| field | tipe | catatan |
|---|---|---|
| id | long (PK, auto) | |
| nama | String | |
| hargaJual | int | rupiah |
| kategori | String | COFFEE \| NON_COFFEE \| TEA |

### Bahan
| field | tipe | catatan |
|---|---|---|
| id | long (PK, auto) | |
| nama | String | |
| satuan | String | gr \| ml \| pcs \| lembar |
| stok | double | diubah manual |
| hargaBeli | int | per satuan |

### MenuBahan (tabel resep — relasi many-to-many)
| field | tipe | catatan |
|---|---|---|
| id | long (PK, auto) | |
| menuId | long (FK → Menu) | |
| bahanId | long (FK → Bahan) | |
| takaran | double | jumlah bahan untuk 1 menu |

### Transaksi
| field | tipe | catatan |
|---|---|---|
| id | long (PK, auto) | |
| tanggal | long | epoch millis |
| total | int | |
| bayar | int | uang diterima |
| kembalian | int | |

### ItemTransaksi
| field | tipe | catatan |
|---|---|---|
| id | long (PK, auto) | |
| transaksiId | long (FK → Transaksi) | |
| menuId | long (FK → Menu) | |
| namaMenu | String | **snapshot** nama saat transaksi |
| hargaSatuan | int | **snapshot** harga saat transaksi |
| qty | int | |
| subtotal | int | hargaSatuan × qty |

### Pengeluaran
| field | tipe | catatan |
|---|---|---|
| id | long (PK, auto) | |
| tanggal | long | epoch millis |
| jenis | String | BELI_BAHAN \| LAINNYA |
| keterangan | String | |
| jumlah | int | total biaya (rupiah) |
| bahanId | Long (nullable, FK → Bahan) | diisi jika BELI_BAHAN |
| jumlahBahan | Double (nullable) | jumlah stok yang ditambah |

**Relasi:** Menu 1—∞ MenuBahan ∞—1 Bahan · Transaksi 1—∞ ItemTransaksi · Bahan 0/1—∞ Pengeluaran.

---

## 5. Aturan Bisnis & Logika Kunci

1. **Snapshot harga & nama** disimpan di `ItemTransaksi` saat transaksi dibuat. Laporan lama tidak berubah meski harga menu diubah kemudian.
2. **Stok bahan otomatis berkurang saat penjualan:** tiap menu terjual mengurangi `Bahan.stok` sesuai resep (`Σ takaran × qty`), dalam satu DB-transaction bersama simpan transaksi. Stok boleh jadi negatif agar penjualan tidak terblokir.
3. **Beli bahan menambah stok:** `Pengeluaran` ber-`jenis = BELI_BAHAN` dengan `bahanId` akan menambah `Bahan.stok += jumlahBahan` (lakukan dalam satu transaksi DB).
4. **HPP / modal per menu** = Σ (`takaran` × `Bahan.hargaBeli`) atas semua baris resep menu tersebut.
5. **Kembalian** = `bayar − total` (validasi `bayar ≥ total`).
6. **Simpan transaksi** dalam satu DB-transaction: insert `Transaksi` + semua `ItemTransaksi`.
7. **Agregasi Dashboard & Laporan** (per periode minggu ini / bulan ini):
   - Uang masuk = Σ `Transaksi.total`
   - Uang keluar = Σ `Pengeluaran.jumlah`
   - Selisih (laba kotor) = masuk − keluar
8. **Format rupiah** konsisten via util (mis. `Rp 10.000`), tanpa desimal.

---

## 6. Daftar Layar (mengacu Figma)

| # | Layar | Komponen utama | Navigasi/Interaksi |
|---|---|---|---|
| 1 | Loading (Splash) | Logo, nama, spinner | Auto → Onboarding (atau Dashboard jika onboarding sudah pernah) |
| 2–4 | Onboarding (3 slide) | Ilustrasi, judul, deskripsi, dots, tombol | Lanjut → slide berikut · Lewati/Mulai → Dashboard |
| 5 | Dashboard | Toggle minggu/bulan, kartu masuk/keluar/selisih, grafik harian, menu terlaris, ikon export | Bottom nav · ikon export → Laporan |
| 6 | Penjualan | Cari, kategori, grid menu, ringkasan pesanan, tombol Bayar | Tambah menu ke keranjang · Bayar → Pembayaran |
| 7 | Pembayaran | Total, input uang diterima, tombol cepat, kembalian | Selesai & cetak struk → Struk |
| 8 | Struk | Preview struk, total/tunai/kembalian | Cetak (thermal) · Bagikan |
| 9 | Riwayat | Ringkasan harian, daftar transaksi | Ketuk baris → detail |
| 10 | Kelola (hub) | 3 kartu: menu, bahan, pengeluaran | → layar terkait |
| 11 | Kelola menu / Tambah menu | Form nama, harga, kategori, **resep**, estimasi HPP | Tambah bahan ke resep · Simpan |
| 12 | Kelola bahan | Daftar bahan + stok, penanda "Menipis", tombol + | CRUD bahan |
| 13 | Catat pengeluaran | Jenis, pilih bahan, jumlah, biaya, tanggal | Simpan (menambah stok bila beli bahan) |
| 14 | Laporan keuangan | Periode, total masuk/keluar/selisih, rincian, **Export ke Excel** | Export → file CSV/XLSX |

---

## 7. Data Seed (menu Tamzha Kopi)

Isi otomatis saat database pertama dibuat.

**COFFEE**
| nama | harga |
|---|---|
| Americano | 8.000 |
| Latte Tamzha | 9.000 |
| Kopi Susu | 10.000 |
| Gula Aren Blend | 10.000 |
| Gula Aren Full Arabica | 11.000 |
| Sanger | 11.000 |
| Kopi Pandan | 11.000 |
| Vanilla Latte | 13.000 |
| Butterscotch | 13.000 |
| Caramel | 13.000 |

**NON COFFEE**
| nama | harga |
|---|---|
| Coklat | 11.000 |
| Matcha | 13.000 |
| Taro | 13.000 |
| Red Velvet | 13.000 |
| Manggo Milk | 14.000 |

**TEA**
| nama | harga |
|---|---|
| Lemon Tea | 7.000 |
| Lychee Tea | 7.000 |

> Catatan: brosur juga punya "Kopi Mini/Tanpa Es" dan menu **Literan** (botol: Americano 63k, Latte 70k, Kopi Susu/Blend 78k, Arabica/Pandan/Sanger/Coklat 86k, Caramel/Butter/Vanilla/Matcha/Taro/Red 102k, Manggo Milk 110k, Lemon/Lychee Tea 53k). Bisa ditambahkan belakangan sebagai kategori/varian tersendiri.

---

## 8. Struktur Package (saran)

```
com.tamzhakopi.kasir
├── data
│   ├── local        (entity, DAO, AppDatabase, TypeConverter, seed)
│   └── repository   (Repository per domain)
├── ui
│   ├── splash
│   ├── onboarding
│   ├── dashboard
│   ├── penjualan
│   ├── pembayaran
│   ├── struk
│   ├── riwayat
│   ├── kelola
│   │   ├── menu
│   │   ├── bahan
│   │   └── pengeluaran
│   └── laporan
├── viewmodel
└── util            (CurrencyUtil, DateUtil, PrinterEscPos, ExcelExporter)
```

---

## 9. Rencana Implementasi (Milestone untuk Claude Code)

Kerjakan berurutan; tiap milestone bisa jadi satu Issue di GitHub.

- **M0 — Setup:** project baru, dependency (Room, Material, Navigation, MPAndroidChart, printer, POI/CSV), tema warna merah Tamzha Kopi, struktur package, BottomNavigationView dengan 4 tab.
- **M1 — Data layer:** semua entity + DAO + `AppDatabase` + Repository + seed menu. Sertakan query agregasi untuk dashboard/laporan.
- **M2 — Penjualan → Pembayaran → Struk:** grid menu, keranjang in-memory, hitung total, input bayar & kembalian, simpan transaksi (DB-transaction), tampilkan struk.
- **M3 — Kelola menu (+resep) & Kelola bahan:** CRUD menu dengan editor resep + estimasi HPP; CRUD bahan dengan stok & penanda menipis.
- **M4 — Catat pengeluaran:** form pengeluaran; bila BELI_BAHAN, tambah stok bahan terkait.
- **M5 — Dashboard:** agregasi minggu/bulan, kartu masuk/keluar/selisih, grafik penjualan harian (MPAndroidChart), menu terlaris.
- **M6 — Riwayat:** daftar transaksi + ringkasan harian + detail struk.
- **M7 — Laporan + Export:** layar laporan, rincian per periode, export ke CSV (default) / XLSX, lalu share/simpan via `FileProvider`.
- **M8 — Onboarding + Splash:** splash 1,5 dtk, 3 slide onboarding (ViewPager2), simpan flag `onboarding_done` di SharedPreferences.
- **M9 — Cetak struk thermal:** koneksi printer Bluetooth ESC/POS, format struk, tombol Cetak.
- **M10 — Polish & test:** validasi input, unit test untuk perhitungan total/kembalian/HPP, rapikan UI sesuai Figma.

---

## 10. Detail Fitur Khusus

**Cetak struk (ESC/POS):** koneksi ke printer thermal Bluetooth memakai perintah ESC/POS (bukan print biasa). Format: nama toko, alamat, tanggal/jam, daftar item (nama, qty, subtotal), total, tunai, kembalian, ucapan terima kasih. Tangani izin Bluetooth (Android 12+ butuh `BLUETOOTH_CONNECT`).

**Export keuangan:** kumpulkan `Transaksi` (pemasukan) dan `Pengeluaran` (uang keluar) pada periode terpilih → tulis ke file. Default **CSV** (kolom: Tanggal, Jenis, Keterangan, Masuk, Keluar) yang langsung terbaca di Excel. Opsi **.xlsx** via Apache POI bila ingin format Excel asli. Simpan ke penyimpanan lalu bagikan via `Intent.ACTION_SEND` + `FileProvider`.

---

## 11. Di Luar Lingkup MVP

- Metode pembayaran lain (QRIS, kartu, transfer)
- Multi-pengguna / hak akses
- Multi-cabang & sinkronisasi cloud
- Login/keamanan PIN
- Menu Literan sebagai modul terpisah

---

*Versi PRD: 1.0 — siap dipakai sebagai konteks awal di Claude Code.*
