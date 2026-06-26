package com.tamzhakopi.kasir.ui.riwayat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.tamzhakopi.kasir.databinding.FragmentRiwayatBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;
import com.tamzhakopi.kasir.util.DateUtil;
import com.tamzhakopi.kasir.R;

import java.util.List;

/**
 * Layar 9 — Riwayat. Ringkasan + daftar transaksi dengan filter periode
 * (Hari ini / Minggu ini / Bulan ini), ketuk baris → detail struk.
 * Lihat PRD §6 & milestone M6.
 */
public class RiwayatFragment extends Fragment {

    private FragmentRiwayatBinding binding;
    private RiwayatViewModel viewModel;
    private RiwayatAdapter adapter;

    /** Label periode aktif, dipakai untuk ringkasan & empty-state. */
    private String periodeLabel = "Hari ini";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRiwayatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(RiwayatViewModel.class);
        setupRecyclerView();
        setupFilter();

        viewModel.getRiwayat().observe(getViewLifecycleOwner(), this::updateUI);
    }

    private void setupRecyclerView() {
        adapter = new RiwayatAdapter(item -> {
            Bundle bundle = new Bundle();
            bundle.putLong("transaksiId", item.id);
            androidx.navigation.Navigation.findNavController(requireView())
                    .navigate(R.id.action_riwayat_to_struk, bundle);
        });
        binding.rvRiwayat.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvRiwayat.setAdapter(adapter);
    }

    /** Dropdown "Hari ini" → pilih periode tampilan riwayat. */
    private void setupFilter() {
        binding.tvFilter.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), v);
            popup.getMenu().add(0, 0, 0, "Hari ini");
            popup.getMenu().add(0, 1, 1, "Minggu ini");
            popup.getMenu().add(0, 2, 2, "Bulan ini");
            popup.setOnMenuItemClickListener(item -> {
                long[] rentang;
                switch (item.getItemId()) {
                    case 1:
                        periodeLabel = "Minggu ini";
                        rentang = DateUtil.rentangMingguIni();
                        break;
                    case 2:
                        periodeLabel = "Bulan ini";
                        rentang = DateUtil.rentangBulanIni();
                        break;
                    default:
                        periodeLabel = "Hari ini";
                        rentang = DateUtil.rentangHariIni();
                        break;
                }
                binding.tvFilter.setText(periodeLabel);
                viewModel.setRentang(rentang);
                return true;
            });
            popup.show();
        });
    }

    private void updateUI(List<RiwayatItem> items) {
        adapter.submitList(items);

        boolean kosong = items.isEmpty();
        binding.rvRiwayat.setVisibility(kosong ? View.GONE : View.VISIBLE);
        binding.tvEmpty.setVisibility(kosong ? View.VISIBLE : View.GONE);
        binding.tvEmpty.setText("Belum ada transaksi " + periodeLabel.toLowerCase());

        // Ringkasan masuk vs keluar untuk periode aktif (PRD §5 poin 7).
        int masuk = 0;
        int keluar = 0;
        for (RiwayatItem item : items) {
            if (item.pengeluaran) {
                keluar += item.jumlah;
            } else {
                masuk += item.jumlah;
            }
        }
        binding.tvRingkasanLabel.setText(periodeLabel + " · " + items.size() + " transaksi");
        binding.tvMasuk.setText(CurrencyUtil.format(masuk));
        binding.tvKeluar.setText(CurrencyUtil.format(keluar));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
