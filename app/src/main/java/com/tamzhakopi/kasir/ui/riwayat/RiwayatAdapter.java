package com.tamzhakopi.kasir.ui.riwayat;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.databinding.ItemRiwayatBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.ViewHolder> {

    private final List<RiwayatItem> items = new ArrayList<>();
    private final OnItemClickListener listener;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", new Locale("id", "ID"));

    public interface OnItemClickListener {
        void onItemClick(RiwayatItem item);
    }

    public RiwayatAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<RiwayatItem> newList) {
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
                RiwayatItem oldItem = items.get(oldItemPosition);
                RiwayatItem newItem = newList.get(newItemPosition);
                return oldItem.pengeluaran == newItem.pengeluaran && oldItem.id == newItem.id;
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                RiwayatItem oldItem = items.get(oldItemPosition);
                RiwayatItem newItem = newList.get(newItemPosition);
                return oldItem.tanggal == newItem.tanggal
                        && oldItem.jumlah == newItem.jumlah
                        && oldItem.judul.equals(newItem.judul)
                        && oldItem.subjudul.equals(newItem.subjudul);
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

        void bind(RiwayatItem item) {
            binding.tvJudul.setText(item.judul);
            binding.tvMeta.setText(timeFormat.format(new Date(item.tanggal)) + " · " + item.subjudul);

            int colorRes = item.pengeluaran ? R.color.tamzha_danger : R.color.tamzha_success;
            String prefix = item.pengeluaran ? "− " : "+ ";
            binding.tvJumlah.setTextColor(
                    ContextCompat.getColor(binding.getRoot().getContext(), colorRes));
            binding.tvJumlah.setText(prefix + CurrencyUtil.format(item.jumlah));

            // Hanya penjualan yang punya detail struk; pengeluaran tidak bisa diketuk.
            if (item.pengeluaran) {
                binding.getRoot().setOnClickListener(null);
                binding.getRoot().setClickable(false);
            } else {
                binding.getRoot().setClickable(true);
                binding.getRoot().setOnClickListener(v -> {
                    if (listener != null) listener.onItemClick(item);
                });
            }
        }
    }
}
