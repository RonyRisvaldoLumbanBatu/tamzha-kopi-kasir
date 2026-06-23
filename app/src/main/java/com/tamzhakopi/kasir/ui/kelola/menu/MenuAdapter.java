package com.tamzhakopi.kasir.ui.kelola.menu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.Menu;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.util.ArrayList;
import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    private List<Menu> originalList = new ArrayList<>();
    private List<Menu> filteredList = new ArrayList<>();
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Menu menu);
    }

    public MenuAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setList(List<Menu> newList) {
        this.originalList = newList != null ? newList : new ArrayList<>();
        this.filteredList = new ArrayList<>(originalList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        filteredList.clear();
        if (query == null || query.trim().isEmpty()) {
            filteredList.addAll(originalList);
        } else {
            String lowerQuery = query.toLowerCase().trim();
            for (Menu menu : originalList) {
                if (menu.nama.toLowerCase().contains(lowerQuery)) {
                    filteredList.add(menu);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_menu, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        holder.bind(filteredList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNamaMenu;
        private final TextView tvDetailMenu;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaMenu = itemView.findViewById(R.id.tv_nama_menu);
            tvDetailMenu = itemView.findViewById(R.id.tv_detail_menu);
        }

        public void bind(final Menu menu, final OnItemClickListener listener) {
            tvNamaMenu.setText(menu.nama);
            
            // Format kategori: capitalize or keep as is.
            String kategoriText = menu.kategori.replace("_", " ");
            if (kategoriText.equalsIgnoreCase("TEA")) {
                kategoriText = "Tea";
            } else if (kategoriText.equalsIgnoreCase("COFFEE")) {
                kategoriText = "Coffee";
            } else if (kategoriText.equalsIgnoreCase("NON COFFEE")) {
                kategoriText = "Non Coffee";
            }
            
            String detailText = kategoriText + " · " + CurrencyUtil.format(menu.hargaJual);
            tvDetailMenu.setText(detailText);

            itemView.setOnClickListener(v -> listener.onItemClick(menu));
        }
    }
}
