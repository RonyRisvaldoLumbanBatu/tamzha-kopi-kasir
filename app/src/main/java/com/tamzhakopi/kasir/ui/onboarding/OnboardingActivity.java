package com.tamzhakopi.kasir.ui.onboarding;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.tamzhakopi.kasir.MainActivity;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.databinding.ActivityOnboardingBinding;
import com.tamzhakopi.kasir.ui.splash.SplashActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * OnboardingActivity manages the onboarding flow, consisting of 3 slides,
 * progress dots indicators, navigation controls, and saving the completion flag.
 */
public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Prepare onboarding slides data (refer to brand assets in PRD §3)
        List<OnboardingSlide> slides = new ArrayList<>();
        slides.add(new OnboardingSlide(
                R.drawable.ic_penjualan,
                "Catat Penjualan Cepat",
                "Catat pesanan pelanggan, kelola keranjang, hitung kembalian instan, dan simpan penjualan offline."
        ));
        slides.add(new OnboardingSlide(
                R.drawable.ic_menu_book,
                "Stok & Resep Bahan",
                "Pantau ketersediaan bahan baku kopi dan resep menu untuk mengetahui estimasi HPP (modal) secara akurat."
        ));
        slides.add(new OnboardingSlide(
                R.drawable.ic_dashboard,
                "Laporan & Analisis",
                "Pantau ringkasan pemasukan, pengeluaran operasional, menu terlaris, dan ekspor laporan langsung ke Excel."
        ));

        // Setup ViewPager2 and adapter
        OnboardingAdapter adapter = new OnboardingAdapter(slides);
        binding.viewPager.setAdapter(adapter);

        // Setup indicator dots
        setupIndicators(slides.size());
        setCurrentIndicator(0);

        // ViewPager2 page change listener
        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                setCurrentIndicator(position);

                if (position == slides.size() - 1) {
                    binding.btnSkip.setVisibility(View.GONE);
                    binding.btnNext.setText("Mulai");
                } else {
                    binding.btnSkip.setVisibility(View.VISIBLE);
                    binding.btnNext.setText("Lanjut");
                }
            }
        });

        // Set click listeners for buttons
        binding.btnSkip.setOnClickListener(v -> selesaiOnboarding());

        binding.btnNext.setOnClickListener(v -> {
            int currentItem = binding.viewPager.getCurrentItem();
            if (currentItem < slides.size() - 1) {
                binding.viewPager.setCurrentItem(currentItem + 1);
            } else {
                selesaiOnboarding();
            }
        });
    }

    /**
     * Initializes the indicator dots layout with inactive state.
     */
    private void setupIndicators(int count) {
        binding.layoutDots.removeAllViews();
        int margin = (int) (4 * getResources().getDisplayMetrics().density);
        int size = (int) (8 * getResources().getDisplayMetrics().density);

        for (int i = 0; i < count; i++) {
            ImageView imageView = new ImageView(this);
            imageView.setBackgroundResource(R.drawable.bg_onboarding_dot_inactive);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(margin, 0, margin, 0);

            binding.layoutDots.addView(imageView, params);
        }
    }

    /**
     * Updates indicator dots visual states (active capsule vs inactive circle).
     */
    private void setCurrentIndicator(int index) {
        int childCount = binding.layoutDots.getChildCount();
        float density = getResources().getDisplayMetrics().density;
        
        for (int i = 0; i < childCount; i++) {
            ImageView imageView = (ImageView) binding.layoutDots.getChildAt(i);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) imageView.getLayoutParams();
            
            if (i == index) {
                imageView.setBackgroundResource(R.drawable.bg_onboarding_dot_active);
                params.width = (int) (20 * density);
            } else {
                imageView.setBackgroundResource(R.drawable.bg_onboarding_dot_inactive);
                params.width = (int) (8 * density);
            }
            
            imageView.setLayoutParams(params);
        }
    }

    /**
     * Save onboarding flag to SharedPreferences, start MainActivity, and finish.
     */
    private void selesaiOnboarding() {
        SharedPreferences prefs = getSharedPreferences(SplashActivity.PREFS, MODE_PRIVATE);
        prefs.edit().putBoolean(SplashActivity.KEY_ONBOARDING_DONE, true).apply();

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
