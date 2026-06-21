package com.tamzhakopi.kasir;

import android.app.Application;

/**
 * Kelas Application aplikasi. Tempat inisialisasi global bila diperlukan
 * (mis. preferensi, crash logger). Database diakses lewat
 * {@link com.tamzhakopi.kasir.data.local.AppDatabase#getInstance(android.content.Context)}.
 */
public class TamzhaApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // TODO: inisialisasi global bila perlu.
    }
}
