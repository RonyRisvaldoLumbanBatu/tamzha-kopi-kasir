package com.tamzhakopi.kasir.ui.struk;

import android.content.Intent;
import android.os.Bundle;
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
import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.data.local.entity.Transaksi;
import com.tamzhakopi.kasir.databinding.FragmentStrukBinding;
import com.tamzhakopi.kasir.util.PrinterEscPos;
import com.tamzhakopi.kasir.viewmodel.PenjualanViewModel;

import java.util.List;

public class StrukFragment extends Fragment {

    private FragmentStrukBinding binding;
    private PenjualanViewModel viewModel;
    private String cleanReceiptText = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStrukBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(PenjualanViewModel.class);

        setupReceiptPreview();
        setupActions();
    }

    private void setupReceiptPreview() {
        Transaksi transaksi = viewModel.getLastSavedTransaksi().getValue();
        List<ItemTransaksi> items = viewModel.getLastSavedItems().getValue();

        if (transaksi == null || items == null || items.isEmpty()) {
            binding.tvStrukPreview.setText("Tidak ada transaksi terbaru untuk ditampilkan.");
            binding.btnCetak.setEnabled(false);
            binding.btnBagikan.setEnabled(false);
            return;
        }

        String rawReceipt = PrinterEscPos.susunStruk(transaksi, items);
        
        // Strip formatting tags for plain text preview and sharing
        cleanReceiptText = rawReceipt
                .replaceAll("\\[[CLR]\\]", "")
                .replaceAll("<b>", "")
                .replaceAll("</b>", "");

        binding.tvStrukPreview.setText(cleanReceiptText);
    }

    private void setupActions() {
        binding.btnCetak.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Mencetak struk thermal via Bluetooth...", Toast.LENGTH_SHORT).show();
            // In a full implementation, this triggers connection and EscPosPrinter printing.
        });

        binding.btnBagikan.setOnClickListener(v -> {
            if (cleanReceiptText.isEmpty()) return;

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Struk Tamzha Kopi");
            shareIntent.putExtra(Intent.EXTRA_TEXT, cleanReceiptText);
            startActivity(Intent.createChooser(shareIntent, "Bagikan Struk"));
        });

        binding.btnTransaksiBaru.setOnClickListener(v -> {
            viewModel.clearCart();
            // Pop backstack to PenjualanFragment and clear intermediate screens
            Navigation.findNavController(v).popBackStack(R.id.penjualanFragment, false);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
