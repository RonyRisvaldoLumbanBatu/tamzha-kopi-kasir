package com.tamzhakopi.kasir;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tamzhakopi.kasir.data.repository.TamzhaRepository;
import com.tamzhakopi.kasir.databinding.ActivityMainBinding;

import java.util.Arrays;
import java.util.HashSet;

/**
 * Activity tunggal yang menampung seluruh layar lewat Navigation Component.
 * BottomNavigationView terhubung ke 4 tab utama: Dashboard, Penjualan, Riwayat, Kelola.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHostFragment.getNavController();

        BottomNavigationView bottomNav = binding.bottomNav;
        NavigationUI.setupWithNavController(bottomNav, navController);

        // 4 tab utama dianggap top-level (tanpa tombol back di toolbar masing-masing).
        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                new HashSet<>(Arrays.asList(
                        R.id.dashboardFragment,
                        R.id.penjualanFragment,
                        R.id.riwayatFragment,
                        R.id.kelolaFragment)))
                .build();

        // Sembunyikan bottom nav di layar selain 4 tab utama.
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            boolean isTopLevel = appBarConfiguration.getTopLevelDestinations().contains(id);
            bottomNav.setVisibility(isTopLevel ? android.view.View.VISIBLE : android.view.View.GONE);
        });
    }
}
