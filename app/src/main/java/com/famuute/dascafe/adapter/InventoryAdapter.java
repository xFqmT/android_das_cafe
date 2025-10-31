package com.famuute.dascafe.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.famuute.dascafe.R;
import com.famuute.dascafe.model.Ingredient;
import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder> {

    private Context context;
    private List<Ingredient> ingredients;
    private OnInventoryItemClickListener listener;

    public interface OnInventoryItemClickListener {
        void onEditClick(Ingredient ingredient);
        void onAdjustStockClick(Ingredient ingredient);
    }

    public InventoryAdapter(Context context, List<Ingredient> ingredients, OnInventoryItemClickListener listener) {
        this.context = context;
        this.ingredients = ingredients;
        this.listener = listener;
    }

    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_inventory, parent, false);
        return new InventoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InventoryViewHolder holder, int position) {
        Ingredient ingredient = ingredients.get(position);
        
        holder.nameText.setText(ingredient.getName());
        holder.unitText.setText(ingredient.getUnit());
        holder.currentStockText.setText(ingredient.getFormattedCurrentStock());
        holder.minLevelText.setText(ingredient.getFormattedMinStock());
        holder.costText.setText(ingredient.getFormattedCost());
        
        // Set status
        holder.statusText.setText(ingredient.getStockStatus());
        if (ingredient.isLowStock()) {
            holder.statusText.setTextColor(Color.parseColor("#DC2626")); // Red
            holder.statusText.setBackgroundResource(R.drawable.status_low_stock);
        } else {
            holder.statusText.setTextColor(Color.parseColor("#059669")); // Green
            holder.statusText.setBackgroundResource(R.drawable.status_in_stock);
        }

        // Set click listeners
        holder.editButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(ingredient);
            }
        });

        holder.adjustStockButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAdjustStockClick(ingredient);
            }
        });
    }

    @Override
    public int getItemCount() {
        return ingredients.size();
    }

    public void updateIngredients(List<Ingredient> newIngredients) {
        this.ingredients = newIngredients;
        notifyDataSetChanged();
    }

    static class InventoryViewHolder extends RecyclerView.ViewHolder {
        TextView nameText, unitText, currentStockText, minLevelText, costText, statusText;
        Button editButton, adjustStockButton;

        public InventoryViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.ingredient_name);
            unitText = itemView.findViewById(R.id.ingredient_unit);
            currentStockText = itemView.findViewById(R.id.current_stock);
            minLevelText = itemView.findViewById(R.id.min_level);
            costText = itemView.findViewById(R.id.cost_per_unit);
            statusText = itemView.findViewById(R.id.status_text);
            editButton = itemView.findViewById(R.id.edit_button);
            adjustStockButton = itemView.findViewById(R.id.adjust_stock_button);
        }
    }
}
