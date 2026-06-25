package com.tamzhakopi.kasir.ui.riwayat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.tamzhakopi.kasir.data.local.entity.TransaksiWithCount;
import com.tamzhakopi.kasir.databinding.FragmentRiwayatBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;
import com.tamzhakopi.kasir.R;

import java.util.List;

/**
 * Layar 9 — Riwayat. Ringkasan harian + daftar transaksi, ketuk baris → detail struk.
 * Lihat PRD §6 & milestone M6.
 */
public class RiwayatFragment extends Fragment {

    private FragmentRiwayatBinding binding;
    private RiwayatViewModel viewModel;
    private RiwayatAdapter adapter;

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

        viewModel.getRiwayat().observe(getViewLifecycleOwner(), this::updateUI);
    }

    private void setupRecyclerView() {
        adapter = new RiwayatAdapter(transaksi -> {
            Bundle bundle = new Bundle();
            bundle.putLong("transaksiId", transaksi.id);
            androidx.navigation.Navigation.findNavController(requireView())
                    .navigate(R.id.action_riwayat_to_struk, bundle);
        });
        binding.rvRiwayat.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvRiwayat.setAdapter(adapter);
    }

    private void updateUI(List<TransaksiWithCount> transactions) {
        adapter.submitList(transactions);

        boolean kosong = transactions.isEmpty();
        binding.rvRiwayat.setVisibility(kosong ? View.GONE : View.VISIBLE);
        binding.tvEmpty.setVisibility(kosong ? View.VISIBLE : View.GONE);

        // Update Ringkasan (PRD §5 poin 7)
        int totalHariIni = 0;
        for (TransaksiWithCount t : transactions) {
            totalHariIni += t.total;
        }

        binding.tvRingkasanLabel.setText("Total hari ini · " + transactions.size() + " transaksi");
        binding.tvRingkasanTotal.setText(CurrencyUtil.format(totalHariIni));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
