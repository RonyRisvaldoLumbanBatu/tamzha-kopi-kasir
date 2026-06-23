package com.tamzhakopi.kasir.ui.kelola.bahan;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.data.local.entity.Bahan;
import com.tamzhakopi.kasir.databinding.ItemBahanBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.util.ArrayList;
import java.util.List;

public class KelolaBahanAdapter extends RecyclerView.Adapter<KelolaBahanAdapter.ViewHolder> {

    public interface OnBahanClickListener {
        void onBahanClick(Bahan bahan);
    }

    private final List<Bahan> bahanList = new ArrayList<>();
    private final OnBahanClickListener listener;

    public KelolaBahanAdapter(OnBahanClickListener listener) {
        this.listener = listener;
    }

    public void setBahanList(List<Bahan> bahans) {
        this.bahanList.clear();
        if (bahans != null) {
            this.bahanList.addAll(bahans);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBahanBinding binding = ItemBahanBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(bahanList.get(position));
    }

    @Override
    public int getItemCount() {
        return bahanList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemBahanBinding binding;

        public ViewHolder(@NonNull ItemBahanBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Bahan bahan) {
            binding.tvBahanNama.setText(bahan.nama);
            binding.tvBahanHargaBeli.setText("Harga Beli: " + CurrencyUtil.format(bahan.hargaBeli) + " / " + bahan.satuan);
            
            // Format stock: if it's integer, format as whole number, else decimal
            String stockStr;
            if (bahan.stok == (long) bahan.stok) {
                stockStr = String.format("%d", (long) bahan.stok);
            } else {
                stockStr = String.format("%.2f", bahan.stok);
            }
            binding.tvBahanStok.setText(stockStr + " " + bahan.satuan);

            // Warning threshold is <= 5.0 (PRD milestone M3)
            binding.tvWarningBadge.setVisibility(bahan.stok <= 5.0 ? View.VISIBLE : View.GONE);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onBahanClick(bahan);
            });
        }
    }
}
