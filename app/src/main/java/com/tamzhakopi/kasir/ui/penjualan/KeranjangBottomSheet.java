package com.tamzhakopi.kasir.ui.penjualan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.util.CurrencyUtil;

public class KeranjangBottomSheet extends BottomSheetDialogFragment {

    public static final String TAG = "KeranjangBottomSheet";

    private KeranjangViewModel viewModel;
    private KeranjangAdapter adapter;
    private TextView tvTotalSheet;
    private MaterialButton btnCheckout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_keranjang_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(KeranjangViewModel.class);

        ImageView btnClose = view.findViewById(R.id.btn_close);
        btnClose.setOnClickListener(v -> dismiss());

        RecyclerView rvCart = view.findViewById(R.id.rv_cart);
        tvTotalSheet = view.findViewById(R.id.tv_total_sheet);
        btnCheckout = view.findViewById(R.id.btn_checkout);

        adapter = new KeranjangAdapter(new KeranjangAdapter.OnCartItemClickListener() {
            @Override
            public void onMinusClick(com.tamzhakopi.kasir.data.local.entity.ItemTransaksi item) {
                viewModel.kurangiQty(item.menuId);
            }

            @Override
            public void onPlusClick(com.tamzhakopi.kasir.data.local.entity.ItemTransaksi item) {
                viewModel.tambahQty(item.menuId);
            }
        });

        rvCart.setAdapter(adapter);

        viewModel.getKeranjang().observe(getViewLifecycleOwner(), items -> {
            if (items == null || items.isEmpty()) {
                dismiss();
                return;
            }
            adapter.submitList(items);
            tvTotalSheet.setText(CurrencyUtil.format(viewModel.getTotal()));
            btnCheckout.setEnabled(true);
        });

        btnCheckout.setOnClickListener(v -> {
            dismiss();
            Navigation.findNavController(requireActivity(), R.id.nav_host_fragment)
                    .navigate(R.id.action_penjualan_to_pembayaran);
        });
    }
}
