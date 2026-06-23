package com.tamzhakopi.kasir.ui.kelola.menu;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tamzhakopi.kasir.databinding.ItemRecipeIngredientBinding;
import com.tamzhakopi.kasir.util.CurrencyUtil;

import java.util.ArrayList;
import java.util.List;

public class RecipeIngredientAdapter extends RecyclerView.Adapter<RecipeIngredientAdapter.ViewHolder> {

    public static class RecipeRow {
        public long id; // MenuBahan primary key
        public long bahanId;
        public String namaBahan;
        public String satuanBahan;
        public double takaran;
        public int hargaBeliBahan;

        public RecipeRow(long id, long bahanId, String namaBahan, String satuanBahan, double takaran, int hargaBeliBahan) {
            this.id = id;
            this.bahanId = bahanId;
            this.namaBahan = namaBahan;
            this.satuanBahan = satuanBahan;
            this.takaran = takaran;
            this.hargaBeliBahan = hargaBeliBahan;
        }

        public int getCost() {
            return (int) (takaran * hargaBeliBahan);
        }
    }

    public interface OnRecipeRowDeleteListener {
        void onDeleteClick(RecipeRow row);
    }

    private final List<RecipeRow> rows = new ArrayList<>();
    private final OnRecipeRowDeleteListener deleteListener;

    public RecipeIngredientAdapter(OnRecipeRowDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setRows(List<RecipeRow> data) {
        this.rows.clear();
        if (data != null) {
            this.rows.addAll(data);
        }
        notifyDataSetChanged();
    }

    public List<RecipeRow> getRows() {
        return rows;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecipeIngredientBinding binding = ItemRecipeIngredientBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(rows.get(position));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemRecipeIngredientBinding binding;

        public ViewHolder(@NonNull ItemRecipeIngredientBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(RecipeRow row) {
            binding.tvRecipeIngredientName.setText(row.namaBahan);
            binding.tvRecipeIngredientDosage.setText(row.takaran + " " + row.satuanBahan + " (" + CurrencyUtil.format(row.getCost()) + ")");
            binding.btnDeleteIngredient.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onDeleteClick(row);
                }
            });
        }
    }
}
