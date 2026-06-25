package com.tamzhakopi.kasir.ui.penjualan;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.ItemTransaksi;
import com.tamzhakopi.kasir.util.CurrencyUtil;

public class KeranjangAdapter extends ListAdapter<ItemTransaksi, KeranjangAdapter.KeranjangViewHolder> {

    private final OnCartItemClickListener listener;

    public interface OnCartItemClickListener {
        void onMinusClick(ItemTransaksi item);
        void onPlusClick(ItemTransaksi item);
    }

    public KeranjangAdapter(OnCartItemClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public KeranjangViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_keranjang_bottom_sheet, parent, false);
        return new KeranjangViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KeranjangViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class KeranjangViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvMenuName;
        private final TextView tvSubtotal;
        private final TextView tvQty;
        private final MaterialCardView btnMinus;
        private final MaterialCardView btnPlus;

        public KeranjangViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMenuName = itemView.findViewById(R.id.tv_menu_name);
            tvSubtotal = itemView.findViewById(R.id.tv_subtotal);
            tvQty = itemView.findViewById(R.id.tv_qty);
            btnMinus = itemView.findViewById(R.id.btn_minus);
            btnPlus = itemView.findViewById(R.id.btn_plus);
        }

        public void bind(ItemTransaksi item, OnCartItemClickListener listener) {
            tvMenuName.setText(item.namaMenu);
            tvSubtotal.setText(CurrencyUtil.format(item.subtotal));
            tvQty.setText(String.valueOf(item.qty));

            btnMinus.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMinusClick(item);
                }
            });

            btnPlus.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPlusClick(item);
                }
            });
        }
    }

    private static final DiffUtil.ItemCallback<ItemTransaksi> DIFF_CALLBACK = new DiffUtil.ItemCallback<ItemTransaksi>() {
        @Override
        public boolean areItemsTheSame(@NonNull ItemTransaksi oldItem, @NonNull ItemTransaksi newItem) {
            return oldItem.menuId == newItem.menuId;
        }

        @Override
        public boolean areContentsTheSame(@NonNull ItemTransaksi oldItem, @NonNull ItemTransaksi newItem) {
            return oldItem.qty == newItem.qty &&
                    oldItem.subtotal == newItem.subtotal &&
                    oldItem.namaMenu.equals(newItem.namaMenu) &&
                    oldItem.hargaSatuan == newItem.hargaSatuan;
        }
    };
}
