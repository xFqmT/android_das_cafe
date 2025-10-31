package com.famuute.dascafe.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.famuute.dascafe.R;
import com.famuute.dascafe.model.IngredientUsage;
import java.util.List;

public class IngredientUsageAdapter extends RecyclerView.Adapter<IngredientUsageAdapter.ViewHolder> {
    private Context context;
    private List<IngredientUsage> ingredientList;

    public IngredientUsageAdapter(Context context, List<IngredientUsage> ingredientList) {
        this.context = context;
        this.ingredientList = ingredientList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report_single, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        IngredientUsage ingredient = ingredientList.get(position);
        holder.titleText.setText(ingredient.getName());
        holder.valueText.setText(String.format("%.2f %s", ingredient.getQuantity(), ingredient.getUnit()));
        holder.subtitleText.setText("Ingredient used");
        holder.subtitleText.setVisibility(View.VISIBLE);
    }

    @Override
    public int getItemCount() {
        return ingredientList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText, valueText, subtitleText;

        ViewHolder(View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.item_title);
            valueText = itemView.findViewById(R.id.item_value);
            subtitleText = itemView.findViewById(R.id.item_subtitle);
        }
    }
}
