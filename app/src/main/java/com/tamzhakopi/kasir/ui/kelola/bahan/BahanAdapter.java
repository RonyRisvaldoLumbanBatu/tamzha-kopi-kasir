package com.tamzhakopi.kasir.ui.kelola.bahan;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BahanAdapter extends RecyclerView.Adapter<BahanAdapter.BahanViewHolder> {

    private List<Bahan> originalList = new ArrayList<>();
    private List<Bahan> filteredList = new ArrayList<>();
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Bahan bahan);
    }

    public BahanAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setList(List<Bahan> newList) {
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
            for (Bahan bahan : originalList) {
                if (bahan.nama.toLowerCase().contains(lowerQuery)) {
                    filteredList.add(bahan);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BahanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bahan, parent, false);
        return new BahanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BahanViewHolder holder, int position) {
        holder.bind(filteredList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    static class BahanViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNamaBahan;
        private final TextView tvBadgeMenipis;
        private final TextView tvDetailBahan;

        public BahanViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaBahan = itemView.findViewById(R.id.tv_nama_bahan);
            tvBadgeMenipis = itemView.findViewById(R.id.tv_badge_menipis);
            tvDetailBahan = itemView.findViewById(R.id.tv_detail_bahan);
        }

        public void bind(final Bahan bahan, final OnItemClickListener listener) {
            tvNamaBahan.setText(bahan.nama);

            // Format stok
            String stokFormatted = formatStok(bahan.stok);
            String detailText = "Stok " + stokFormatted + " " + bahan.satuan + " · Rp " + CurrencyUtil.formatAngka(bahan.hargaBeli) + "/" + bahan.satuan;
            tvDetailBahan.setText(detailText);

            // Cek status menipis
            boolean isMenipis = false;
            String satuan = bahan.satuan.toLowerCase();
            if (satuan.equals("gr") || satuan.equals("ml")) {
                isMenipis = bahan.stok <= 100;
            } else { // pcs atau lembar
                isMenipis = bahan.stok <= 10;
            }

            if (isMenipis) {
                tvBadgeMenipis.setVisibility(View.VISIBLE);
            } else {
                tvBadgeMenipis.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onItemClick(bahan));
        }

        private String formatStok(double stok) {
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("id", "ID"));
            symbols.setGroupingSeparator('.');
            symbols.setDecimalSeparator(',');
            DecimalFormat format = new DecimalFormat("#,##0.##", symbols);
            return format.format(stok);
        }
    }
}
