package com.tamzhakopi.kasir.ui.kelola.menu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.R;
import com.tamzhakopi.kasir.data.local.entity.ResepDetail;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ResepAdapter extends RecyclerView.Adapter<ResepAdapter.ResepViewHolder> {

    private List<ResepDetail> list = new ArrayList<>();
    private final OnDeleteClickListener deleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(ResepDetail item, int position);
    }

    public ResepAdapter(OnDeleteClickListener deleteClickListener) {
        this.deleteClickListener = deleteClickListener;
    }

    public void setList(List<ResepDetail> newList) {
        this.list = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    public List<ResepDetail> getList() {
        return list;
    }

    @NonNull
    @Override
    public ResepViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resep, parent, false);
        return new ResepViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResepViewHolder holder, int position) {
        holder.bind(list.get(position), position, deleteClickListener);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ResepViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNamaBahan;
        private final TextView tvTakaran;
        private final ImageView btnHapusBahan;

        public ResepViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaBahan = itemView.findViewById(R.id.tv_nama_bahan);
            tvTakaran = itemView.findViewById(R.id.tv_takaran);
            btnHapusBahan = itemView.findViewById(R.id.btn_hapus_bahan);
        }

        public void bind(final ResepDetail item, final int position, final OnDeleteClickListener listener) {
            tvNamaBahan.setText(item.namaBahan);
            
            String takaranStr = formatTakaran(item.takaran) + " " + item.satuanBahan;
            tvTakaran.setText(takaranStr);

            btnHapusBahan.setOnClickListener(v -> listener.onDeleteClick(item, position));
        }

        private String formatTakaran(double takaran) {
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("id", "ID"));
            symbols.setGroupingSeparator('.');
            symbols.setDecimalSeparator(',');
            DecimalFormat format = new DecimalFormat("#,##0.##", symbols);
            return format.format(takaran);
        }
    }
}
