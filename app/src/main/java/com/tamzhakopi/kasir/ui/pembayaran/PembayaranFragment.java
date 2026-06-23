package com.tamzhakopi.kasir.ui.pembayaran;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.databinding.FragmentPembayaranBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;
import com.tamzhakopi.kasir.viewmodel.PenjualanViewModel;

public class PembayaranFragment extends Fragment {

    private FragmentPembayaranBinding binding;
    private PenjualanViewModel viewModel;
    private int totalTagihan = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPembayaranBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(PenjualanViewModel.class);

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        observeViewModel();
        setupQuickCashButtons();
        setupCashInput();
        setupFinalizeButton();
    }

    private void observeViewModel() {
        viewModel.getTotalHarga().observe(getViewLifecycleOwner(), total -> {
            totalTagihan = (total != null) ? total : 0;
            binding.tvTotalTagihan.setText(CurrencyUtil.format(totalTagihan));
        });

        viewModel.getKembalian().observe(getViewLifecycleOwner(), kembalian -> {
            binding.tvKembalian.setText(CurrencyUtil.format(kembalian != null ? kembalian : 0));
        });
    }

    private void setupQuickCashButtons() {
        binding.btnCashPas.setOnClickListener(v -> setCashAmount(totalTagihan));
        binding.btnCash10k.setOnClickListener(v -> setCashAmount(10000));
        binding.btnCash20k.setOnClickListener(v -> setCashAmount(20000));
        binding.btnCash50k.setOnClickListener(v -> setCashAmount(50000));
        binding.btnCash100k.setOnClickListener(v -> setCashAmount(100000));
    }

    private void setCashAmount(int amount) {
        binding.etUangDiterima.setText(String.valueOf(amount));
        binding.etUangDiterima.setSelection(binding.etUangDiterima.getText().length());
        viewModel.setBayarAmount(amount);
    }

    private void setupCashInput() {
        binding.etUangDiterima.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    try {
                        int val = Integer.parseInt(s.toString());
                        viewModel.setBayarAmount(val);
                    } catch (NumberFormatException e) {
                        viewModel.setBayarAmount(0);
                    }
                } else {
                    viewModel.setBayarAmount(0);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFinalizeButton() {
        binding.btnSelesai.setOnClickListener(v -> {
            Integer bayar = viewModel.getBayar().getValue();
            int bayarInt = (bayar != null) ? bayar : 0;

            if (bayarInt < totalTagihan) {
                Toast.makeText(requireContext(), "Uang diterima kurang dari total tagihan!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = viewModel.prosesTransaksi();
            if (success) {
                Navigation.findNavController(v).navigate(R.id.action_pembayaran_to_struk);
            } else {
                Toast.makeText(requireContext(), "Gagal menyimpan transaksi!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
