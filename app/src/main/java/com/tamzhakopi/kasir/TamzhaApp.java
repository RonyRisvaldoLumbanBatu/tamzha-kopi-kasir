package com.tamzhakopi.kasir;

import android.app.Application;

/**
 * Kelas Application aplikasi. Tempat inisialisasi global bila diperlukan
 * (mis. preferensi, crash logger). Database diakses lewat
 * {@link com.tamzhakopi.kasir.data.local.AppDatabase#getInstance(android.content.Context)}.
 */
public class TamzhaApp extends Application {

    static {
        // Bypass MethodHandle issue in Apache POI for Android API < 26
        System.setProperty("org.apache.poi.util.CleanerUtil.unmap", "false");
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // TODO: inisialisasi global bila perlu.
    }
}
