package com.famuute.dascafe.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.famuute.dascafe.R;
import com.famuute.dascafe.model.StaffPerformance;
import java.util.List;

public class StaffPerformanceAdapter extends RecyclerView.Adapter<StaffPerformanceAdapter.ViewHolder> {
    private Context context;
    private List<StaffPerformance> staffList;

    public StaffPerformanceAdapter(Context context, List<StaffPerformance> staffList) {
        this.context = context;
        this.staffList = staffList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report_single, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StaffPerformance staff = staffList.get(position);
        holder.titleText.setText(staff.getName());
        holder.valueText.setText(String.format("Rp %,.0f", staff.getTotalSales()));
        holder.subtitleText.setText("Staff member");
        holder.subtitleText.setVisibility(View.VISIBLE);
    }

    @Override
    public int getItemCount() {
        return staffList.size();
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
