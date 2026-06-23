package com.tamzhakopi.kasir.ui.penjualan;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.databinding.ItemCartDialogBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartQuantityChangeListener {
        void onPlusClick(CartItem item);
        void onMinusClick(CartItem item);
    }

    private final List<CartItem> cartItems = new ArrayList<>();
    private final OnCartQuantityChangeListener listener;

    public CartAdapter(OnCartQuantityChangeListener listener) {
        this.listener = listener;
    }

    public void setCartItems(List<CartItem> items) {
        this.cartItems.clear();
        if (items != null) {
            this.cartItems.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartDialogBinding binding = ItemCartDialogBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(cartItems.get(position));
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemCartDialogBinding binding;

        public CartViewHolder(@NonNull ItemCartDialogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CartItem item) {
            binding.tvCartItemNama.setText(item.getMenu().nama);
            binding.tvCartItemSubtotal.setText(CurrencyUtil.format(item.getSubtotal()));
            binding.tvCartQty.setText(String.valueOf(item.getQty()));

            binding.btnCartPlus.setOnClickListener(v -> {
                if (listener != null) listener.onPlusClick(item);
            });

            binding.btnCartMinus.setOnClickListener(v -> {
                if (listener != null) listener.onMinusClick(item);
            });
        }
    }
}
