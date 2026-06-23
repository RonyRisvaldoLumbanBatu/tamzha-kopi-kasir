package com.tamzhakopi.kasir.ui.kelola.menu;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.databinding.ItemMenuBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.util.ArrayList;
import java.util.List;

public class KelolaMenuAdapter extends RecyclerView.Adapter<KelolaMenuAdapter.ViewHolder> {

    public interface OnMenuClickListener {
        void onMenuClick(Menu menu);
    }

    private final List<Menu> menuList = new ArrayList<>();
    private final OnMenuClickListener listener;

    public KelolaMenuAdapter(OnMenuClickListener listener) {
        this.listener = listener;
    }

    public void setMenuList(List<Menu> menus) {
        this.menuList.clear();
        if (menus != null) {
            this.menuList.addAll(menus);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMenuBinding binding = ItemMenuBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(menuList.get(position));
    }

    @Override
    public int getItemCount() {
        return menuList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemMenuBinding binding;

        public ViewHolder(@NonNull ItemMenuBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Menu menu) {
            binding.tvMenuNama.setText(menu.nama);
            binding.tvMenuKategori.setText(menu.kategori.replace("_", " "));
            binding.tvMenuHarga.setText(CurrencyUtil.format(menu.hargaJual));
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onMenuClick(menu);
            });
        }
    }
}
