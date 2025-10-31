package com.famuute.dascafe.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.famuute.dascafe.R;
import com.famuute.dascafe.model.TopProduct;
import java.util.List;

public class TopProductsAdapter extends RecyclerView.Adapter<TopProductsAdapter.ViewHolder> {
    private Context context;
    private List<TopProduct> products;

    public TopProductsAdapter(Context context, List<TopProduct> products) {
        this.context = context;
        this.products = products;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report_single, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TopProduct product = products.get(position);
        holder.titleText.setText(product.getName());
        holder.valueText.setText(product.getTotalSold() + " sold");
        holder.subtitleText.setText("Top selling product");
        holder.subtitleText.setVisibility(View.VISIBLE);
    }

    @Override
    public int getItemCount() {
        return products.size();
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
