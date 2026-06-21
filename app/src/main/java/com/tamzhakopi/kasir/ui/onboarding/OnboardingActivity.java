package com.tamzhakopi.kasir.ui.onboarding;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.tamzhakopi.kasir.MainActivity;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.ui.splash.SplashActivity;

/**
 * Layar 2–4 — Onboarding 3 slide (ViewPager2). Lihat PRD §6 & milestone M8.
 *
 * TODO (M8):
 *  - Pasang ViewPager2 + adapter 3 slide (ilustrasi, judul, deskripsi).
 *  - Indikator dots & tombol Lanjut / Lewati / Mulai.
 *  - Saat selesai, panggil {@link #selesaiOnboarding()}.
 */
public class OnboardingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        // Placeholder: tombol "Mulai" langsung menyelesaikan onboarding.
        View btnMulai = findViewById(R.id.btn_mulai);
        if (btnMulai != null) {
            btnMulai.setOnClickListener(v -> selesaiOnboarding());
        }
    }

    /** Simpan flag onboarding_done lalu masuk ke Dashboard. */
    private void selesaiOnboarding() {
        SharedPreferences prefs = getSharedPreferences(SplashActivity.PREFS, MODE_PRIVATE);
        prefs.edit().putBoolean(SplashActivity.KEY_ONBOARDING_DONE, true).apply();

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
