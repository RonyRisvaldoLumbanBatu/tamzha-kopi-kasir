package com.tamzhakopi.kasir.ui.splash;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.tamzhakopi.kasir.MainActivity;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.ui.onboarding.OnboardingActivity;

/**
 * Layar 1 — Splash. Tampil ~1,5 detik lalu pindah ke Onboarding
 * (jika belum pernah) atau langsung ke Dashboard.
 * Lihat PRD §6 baris 1 & milestone M8.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1500L;
    public static final String PREFS = "tamzha_prefs";
    public static final String KEY_ONBOARDING_DONE = "onboarding_done";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
            boolean onboardingDone = prefs.getBoolean(KEY_ONBOARDING_DONE, false);

            Intent next = onboardingDone
                    ? new Intent(this, MainActivity.class)
                    : new Intent(this, OnboardingActivity.class);
            startActivity(next);
            finish();
        }, SPLASH_DELAY_MS);
    }
}
