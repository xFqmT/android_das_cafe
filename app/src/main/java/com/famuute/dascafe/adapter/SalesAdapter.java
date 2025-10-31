package com.famuute.dascafe.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.famuute.dascafe.R;
import com.famuute.dascafe.model.Order;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SalesAdapter extends RecyclerView.Adapter<SalesAdapter.ViewHolder> {
    private Context context;
    private List<Order> orders;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public SalesAdapter(Context context, List<Order> orders, OnOrderClickListener listener) {
        this.context = context;
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.sales_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);

        holder.orderIdText.setText("#" + order.getId());
        holder.staffNameText.setText(order.getStaffName());
        holder.totalAmountText.setText(String.format("Rp %,.0f", order.getTotalAmount()));
        holder.paymentMethodText.setText(capitalizeFirst(order.getPaymentMethod()));
        holder.orderDateText.setText(formatDateTime(order.getOrderDate()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderClick(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    private String formatDateTime(String dateTimeString) {
        try {
            // Parse the datetime string from database (yyyy-MM-dd HH:mm:ss)
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = inputFormat.parse(dateTimeString);

            // Format to display format (dd MMM, HH:mm)
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault());
            return outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return dateTimeString; // Return original string if parsing fails
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView orderIdText, staffNameText, totalAmountText, paymentMethodText, orderDateText;

        ViewHolder(View itemView) {
            super(itemView);
            orderIdText = itemView.findViewById(R.id.order_id_text);
            staffNameText = itemView.findViewById(R.id.staff_name_text);
            totalAmountText = itemView.findViewById(R.id.total_amount_text);
            paymentMethodText = itemView.findViewById(R.id.payment_method_text);
            orderDateText = itemView.findViewById(R.id.order_date_text);
        }
    }
}
