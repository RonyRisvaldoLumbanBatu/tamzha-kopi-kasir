package com.tamzhakopi.kasir.ui.riwayat;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.data.local.entity.TransaksiWithCount;
import com.tamzhakopi.kasir.databinding.ItemRiwayatBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.ViewHolder> {

    private final List<TransaksiWithCount> items = new ArrayList<>();
    private final OnItemClickListener listener;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", new Locale("id", "ID"));

    public interface OnItemClickListener {
        void onItemClick(TransaksiWithCount transaksi);
    }

    public RiwayatAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<TransaksiWithCount> newList) {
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
                return items.get(oldItemPosition).id == newList.get(newItemPosition).id;
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                TransaksiWithCount oldItem = items.get(oldItemPosition);
                TransaksiWithCount newItem = newList.get(newItemPosition);
                return oldItem.id == newItem.id
                        && oldItem.tanggal == newItem.tanggal
                        && oldItem.total == newItem.total
                        && oldItem.totalItems == newItem.totalItems;
            }
        });
        items.clear();
        items.addAll(newList);
        diffResult.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRiwayatBinding binding = ItemRiwayatBinding.inflate(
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

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemRiwayatBinding binding;

        ViewHolder(ItemRiwayatBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(TransaksiWithCount item) {
            binding.tvWaktu.setText(timeFormat.format(new Date(item.tanggal)));
            binding.tvJumlahItem.setText(item.totalItems + " item");
            binding.tvTotal.setText(CurrencyUtil.format(item.total));

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });
        }
    }
}
