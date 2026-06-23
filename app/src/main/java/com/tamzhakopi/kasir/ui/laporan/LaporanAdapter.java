package com.tamzhakopi.kasir.ui.laporan;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.databinding.ItemLaporanBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;
import com.tamzhakopi.kasir.util.DateUtil;

import java.util.ArrayList;
import java.util.List;

public class LaporanAdapter extends RecyclerView.Adapter<LaporanAdapter.ViewHolder> {

    private final List<LaporanItem> items = new ArrayList<>();

    public void submitList(List<LaporanItem> newList) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return items.size();
            }

            @Override
            public int getNewListSize() {
                return newList.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                LaporanItem oldItem = items.get(oldItemPosition);
                LaporanItem newItem = newList.get(newItemPosition);
                return oldItem.id == newItem.id && oldItem.isMasuk == newItem.isMasuk;
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                LaporanItem oldItem = items.get(oldItemPosition);
                LaporanItem newItem = newList.get(newItemPosition);
                return oldItem.id == newItem.id
                        && oldItem.isMasuk == newItem.isMasuk
                        && oldItem.tanggal == newItem.tanggal
                        && oldItem.jumlah == newItem.jumlah
                        && oldItem.nama.equals(newItem.nama);
            }
        });
        items.clear();
        items.addAll(newList);
        diffResult.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLaporanBinding binding = ItemLaporanBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemLaporanBinding binding;

        ViewHolder(ItemLaporanBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(LaporanItem item) {
            binding.tvTitle.setText(item.nama);
            binding.tvSubtitle.setText(DateUtil.formatTanggal(item.tanggal));
            binding.tvAmount.setText(CurrencyUtil.format(item.jumlah));

            int colorRes = item.isMasuk ? R.color.tamzha_success : R.color.tamzha_danger;
            binding.tvAmount.setTextColor(ContextCompat.getColor(itemView.getContext(), colorRes));
        }
    }
}
