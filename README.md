# ☕ Tamzha Kopi Kasir

Aplikasi **kasir (POS) Android** untuk warung **Tamzha Kopi** — *offline-first*, berbasis **Java**.
Mencatat penjualan tunai, mengelola menu & resep, memantau stok bahan, mencatat
pengeluaran, dan menampilkan ringkasan keuangan yang bisa di-*export* ke Excel.

> 📄 Dokumen lengkap ada di **[docs/PRD-Tamzha-Kopi-Kasir.md](docs/PRD-Tamzha-Kopi-Kasir.md)**
> 🎨 Desain referensi (Figma, 14 layar): https://www.figma.com/design/fV1GxX6lO0DRrneuVhrRK0

---

## 🧱 Teknologi

| Aspek | Pilihan |
|---|---|
| Bahasa | Java |
| Editor | Antigravity IDE 🪐 / Android Studio |
| Build | Gradle (AGP 8.5) + Android SDK + JDK 17 |
| minSdk / targetSdk | 24 / 34 |
| Database | Room (SQLite), offline-first |
| Arsitektur | MVVM (View → ViewModel → Repository → DAO) + LiveData |
| UI | XML + Material 3, single-Activity + Navigation Component + BottomNavigationView |
| Chart | MPAndroidChart |
| Cetak struk | ESC/POS Bluetooth (DantSu/ESCPOS-ThermalPrinter-Android) |
| Export | CSV (default) / XLSX (Apache POI) |

## 🎨 Brand

| | Warna |
|---|---|
| Aksen utama | `#D81E26` (merah) |
| Tint aktif | `#FBE7E8` |
| Sukses / masuk | `#3B6D11` |
| Bahaya / keluar | `#A32D2D` |
| Export | `#1E7B43` |

Kontak: WA `0853-5864-3389` · IG `@tamzhakopi` · TikTok `@tamzhakopi_`

---

## 🚀 Cara Mulai

> Kamu **belum perlu** menginstal apa pun untuk sekadar membaca repo ini.

### 1) Ambil kodenya
Clone ke folder **KOSONG** (⚠️ jangan clone di dalam folder yang sudah berisi repo — bikin folder nyasar):
```bash
git clone https://github.com/RonyRisvaldoLumbanBatu/tamzha-kopi-kasir.git
cd tamzha-kopi-kasir
git checkout <branch-tugasmu>     # mis. feat/m2-penjualan
```

### 2) Tulis kode — pilih editor
- 🪐 **Antigravity IDE** (dipakai tim — enak, bisa chat & dibantu AI agent). Buka folder project, tulis/edit kode di situ.
- 🧩 **Android Studio** — alternatif all-in-one (editor + emulator + build jadi satu).

### 3) Build & jalankan app
Mau editornya apa pun, **build app tetap butuh Android SDK + JDK 17+**. Cara paling gampang dapetin keduanya: **install Android Studio SEKALI** (otomatis dapat Android SDK + emulator + JDK bawaan) — nggak harus dipakai buat nulis kode.

Lalu build lewat **terminal** (bisa dari dalam Antigravity):
```bash
# Buat file local.properties (sekali saja) berisi lokasi SDK, contoh:
#   Windows : sdk.dir=C:/Users/<kamu>/AppData/Local/Android/Sdk
#   macOS   : sdk.dir=/Users/<kamu>/Library/Android/sdk

./gradlew assembleDebug      # build APK debug   (Windows: gradlew.bat assembleDebug)
./gradlew installDebug       # pasang ke emulator / HP (USB debugging) lalu buka app-nya
```
> `local.properties` otomatis di-*gitignore* (tidak ikut commit). Pertama kali build akan mengunduh Gradle + dependency, jadi agak lama.

Database otomatis terisi **data seed menu Tamzha Kopi** saat app pertama dijalankan.

---

## 📁 Struktur Project

```
com.tamzhakopi.kasir
├── data
│   ├── local        entity, DAO, AppDatabase, SeedData
│   └── repository   TamzhaRepository (logika kunci)
├── ui
│   ├── splash · onboarding · dashboard · penjualan · pembayaran
│   ├── struk · riwayat · laporan
│   └── kelola (menu · bahan · pengeluaran)
├── viewmodel        (dibuat per fitur saat coding)
└── util             CurrencyUtil · DateUtil · ExcelExporter · PrinterEscPos
```

Yang **sudah jadi** di scaffold ini:
- ✅ Project Gradle + dependency lengkap, tema & warna brand
- ✅ Navigasi 4 tab (Dashboard / Penjualan / Riwayat / Kelola) + alur antar-layar
- ✅ Semua entity Room (6) + DAO + `AppDatabase` + seed menu
- ✅ Repository dengan logika `simpanTransaksi` & `catatPengeluaran` (DB-transaction)
- ✅ Util format rupiah, tanggal, export CSV, susun struk ESC/POS
- ✅ 14 layar sebagai *placeholder* yang sudah terhubung — **tinggal isi UI tiap milestone**

---

## 🗺️ Milestone (lihat PRD §9 — tiap item = GitHub Issue)

**Progres: 5 / 11 selesai** ✅ · 2 sedang dikerjakan 🔨

- [x] **M0** — Setup project, dependency, tema, struktur, bottom nav
- [x] **M1** — Data layer (entity + DAO + DB + seed + repository)
- [ ] 🔨 **M2** — Penjualan → Pembayaran → Struk — *@GibranAA*
- [ ] 🔨 **M3** — Kelola menu (+resep, HPP) & Kelola bahan — *@chyntyasriulina*
- [x] **M4** — Catat pengeluaran (tambah stok bila beli bahan)
- [x] **M5** — Dashboard (agregasi + grafik + menu terlaris)
- [x] **M6** — Riwayat transaksi
- [ ] **M7** — Laporan + Export CSV/XLSX
- [ ] **M8** — Onboarding + Splash
- [ ] **M9** — Cetak struk thermal ESC/POS
- [ ] **M10** — Polish & unit test (total/kembalian/HPP)

---

## 🤝 Kerja Tim

Gunakan **GitHub Issues** (satu Issue per milestone) & **Projects** untuk pembagian tugas.
Buat branch per fitur (mis. `feat/m2-penjualan`) lalu Pull Request ke `main`.
