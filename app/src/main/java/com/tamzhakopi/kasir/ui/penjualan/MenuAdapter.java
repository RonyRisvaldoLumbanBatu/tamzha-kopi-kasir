package com.tamzhakopi.kasir.ui.penjualan;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.util.HashMap;
import java.util.Map;

public class MenuAdapter extends ListAdapter<Menu, MenuAdapter.MenuViewHolder> {

    private final OnQtyChangeListener listener;
    private final Map<Long, Integer> cart = new HashMap<>();

    /** Callback saat user menambah / mengurangi jumlah suatu menu. */
    public interface OnQtyChangeListener {
        void onTambah(Menu menu);
        void onKurang(Menu menu);
    }

    protected MenuAdapter(OnQtyChangeListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void updateCart(Map<Long, Integer> newCart) {
        this.cart.clear();
        this.cart.putAll(newCart);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_menu_penjualan, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        Menu menu = getItem(position);
        int qty = cart.containsKey(menu.id) ? cart.get(menu.id) : 0;
        holder.bind(menu, qty, listener);
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvPrice;
        private final TextView tvQty;
        private final MaterialButton btnTambah;
        private final View layoutStepper;
        private final ImageButton btnMinus;
        private final ImageButton btnPlus;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_menu_name);
            tvPrice = itemView.findViewById(R.id.tv_menu_price);
            tvQty = itemView.findViewById(R.id.tv_qty);
            btnTambah = itemView.findViewById(R.id.btn_tambah);
            layoutStepper = itemView.findViewById(R.id.layout_stepper);
            btnMinus = itemView.findViewById(R.id.btn_minus);
            btnPlus = itemView.findViewById(R.id.btn_plus);
        }

        public void bind(Menu menu, int qty, OnQtyChangeListener listener) {
            tvName.setText(menu.nama);
            tvPrice.setText(CurrencyUtil.format(menu.hargaJual));

            if (qty <= 0) {
                btnTambah.setVisibility(View.VISIBLE);
                layoutStepper.setVisibility(View.GONE);
            } else {
                btnTambah.setVisibility(View.GONE);
                layoutStepper.setVisibility(View.VISIBLE);
                tvQty.setText(String.valueOf(qty));
            }

            btnTambah.setOnClickListener(v -> listener.onTambah(menu));
            btnPlus.setOnClickListener(v -> listener.onTambah(menu));
            btnMinus.setOnClickListener(v -> listener.onKurang(menu));
        }
    }

    private static final DiffUtil.ItemCallback<Menu> DIFF_CALLBACK = new DiffUtil.ItemCallback<Menu>() {
        @Override
        public boolean areItemsTheSame(@NonNull Menu oldItem, @NonNull Menu newItem) {
            return oldItem.id == newItem.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Menu oldItem, @NonNull Menu newItem) {
            return oldItem.nama.equals(newItem.nama) &&
                    oldItem.hargaJual == newItem.hargaJual &&
                    oldItem.kategori.equals(newItem.kategori);
        }
    };
}
