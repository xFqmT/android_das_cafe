package com.famuute.dascafe.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.famuute.dascafe.R;
import com.famuute.dascafe.model.LowStockAlert;
import java.util.List;

public class LowStockAdapter extends RecyclerView.Adapter<LowStockAdapter.ViewHolder> {
    private Context context;
    private List<LowStockAlert> alertList;

    public LowStockAdapter(Context context, List<LowStockAlert> alertList) {
        this.context = context;
        this.alertList = alertList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report_single, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LowStockAlert alert = alertList.get(position);
        
        if (alert.getName().equals("No low stock items")) {
            // Handle empty state with better text layout
            holder.titleText.setText("Stock Status");
            holder.valueText.setText("All Well Stocked");
            holder.valueText.setTextColor(0xFF4CAF50); // Green color
            holder.subtitleText.setText("No items need restocking");
        } else {
            holder.titleText.setText(alert.getName());
            holder.valueText.setText(String.format("%.1f / %.1f %s", 
                alert.getCurrentStock(), 
                alert.getMinStockLevel(), 
                alert.getUnit()));
            // Set text color to red for low stock
            holder.valueText.setTextColor(0xFFE53E3E); // Red color
            holder.subtitleText.setText("Low stock alert");
        }
        holder.subtitleText.setVisibility(View.VISIBLE);
    }

    @Override
    public int getItemCount() {
        return alertList.size();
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
