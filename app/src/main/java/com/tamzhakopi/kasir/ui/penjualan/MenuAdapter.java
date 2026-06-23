package com.tamzhakopi.kasir.ui.penjualan;

import android.graphics.Color;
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
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.util.HashMap;
import java.util.Map;

public class MenuAdapter extends ListAdapter<Menu, MenuAdapter.MenuViewHolder> {

    private final OnMenuClickListener listener;
    private final Map<Long, Integer> cart = new HashMap<>();

    public interface OnMenuClickListener {
        void onMenuClick(Menu menu);
    }

    protected MenuAdapter(OnMenuClickListener listener) {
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
        holder.bind(menu, cart.containsKey(menu.id), listener);
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView cardView;
        private final MaterialCardView imageContainer;
        private final TextView tvName;
        private final TextView tvPrice;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            imageContainer = itemView.findViewById(R.id.card_image_container);
            tvName = itemView.findViewById(R.id.tv_menu_name);
            tvPrice = itemView.findViewById(R.id.tv_menu_price);
        }

        public void bind(Menu menu, boolean isSelected, OnMenuClickListener listener) {
            tvName.setText(menu.nama);
            tvPrice.setText(CurrencyUtil.format(menu.hargaJual));

            if (isSelected) {
                // Blue border as seen in design for selected items
                cardView.setStrokeColor(Color.parseColor("#3195E1"));
                cardView.setStrokeWidth(4); // Match the bold look in screenshot
                imageContainer.setStrokeColor(Color.parseColor("#3195E1"));
                imageContainer.setStrokeWidth(4);
            } else {
                cardView.setStrokeColor(Color.parseColor("#F0F0F0"));
                cardView.setStrokeWidth(2);
                imageContainer.setStrokeWidth(0);
            }

            itemView.setOnClickListener(v -> listener.onMenuClick(menu));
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
