package com.tamzhakopi.kasir;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Kelas Application aplikasi. Tempat inisialisasi global bila diperlukan
 * (mis. preferensi, crash logger). Database diakses lewat
 * {@link com.tamzhakopi.kasir.data.local.AppDatabase#getInstance(android.content.Context)}.
 */
public class TamzhaApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Aplikasi didesain khusus mode terang (latar putih/krem). Kunci ke light mode
        // agar tampil konsisten walau HP pengguna sedang dark mode (cegah teks abu &
        // warna komponen yang tidak pas).
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
    }
}
