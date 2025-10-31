package com.famuute.dascafe.adapter;

import android.content.Context;
import android.os.AsyncTask;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import com.bumptech.glide.Glide;
import com.famuute.dascafe.MainActivity;
import com.famuute.dascafe.R;
import java.util.List;

public class ProductAdapterAdmin extends RecyclerView.Adapter<ProductAdapterAdmin.ViewHolder> {
    private List<MainActivity.Product> products;
    private Context context;
    private OnProductEditListener listener;

    public interface OnProductEditListener {
        void onEdit(MainActivity.Product product);
        void onStatusChanged(); // Callback to refresh the list
    }

    public ProductAdapterAdmin(Context context, List<MainActivity.Product> products, OnProductEditListener listener) {
        this.context = context;
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.product_item_editable, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MainActivity.Product p = products.get(position);
        holder.name.setText(p.name);
        holder.price.setText("Rp " + String.format("%,.0f", p.price));
        holder.stock.setText("Stock: " + p.stock);

        // Set status display
        if (p.isActive) {
            holder.status.setText("Active");
            holder.status.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
            holder.status.setBackgroundResource(R.drawable.status_in_stock);
            holder.statusButton.setText("Deactivate");
        } else {
            holder.status.setText("Inactive");
            holder.status.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
            holder.status.setBackgroundResource(R.drawable.status_low_stock);
            holder.statusButton.setText("Activate");
        }

        if (p.imageUrl != null && !p.imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(p.imageUrl)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_no_image)
                    .into(holder.image);
        } else {
            holder.image.setImageResource(R.drawable.ic_no_image);
        }

        holder.editButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(p);
            }
        });

        holder.statusButton.setOnClickListener(v -> {
            if (p.isActive) {
                new DeactivateProductTask(p.id).execute();
            } else {
                new ActivateProductTask(p.id).execute();
            }
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void updateProducts(List<MainActivity.Product> newProducts) {
        this.products = newProducts;
        notifyDataSetChanged();
    }

    // AsyncTask classes for activate/deactivate
    private class ActivateProductTask extends AsyncTask<Void, Void, String> {
        private int productId;

        ActivateProductTask(int productId) {
            this.productId = productId;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/activate_product.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject jsonParam = new JSONObject();
                jsonParam.put("product_id", productId);

                OutputStream os = conn.getOutputStream();
                os.write(jsonParam.toString().getBytes("UTF-8"));
                os.flush();
                os.close();

                // Read the response
                java.io.InputStream in = conn.getInputStream();
                StringBuilder sb = new StringBuilder();
                int ch;
                while ((ch = in.read()) != -1) sb.append((char) ch);
                in.close();
                
                return sb.toString();
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result.startsWith("error")) {
                Toast.makeText(context, "Failed to activate product", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    JSONObject obj = new JSONObject(result);
                    if (obj.getBoolean("success")) {
                        Toast.makeText(context, "Product activated successfully", Toast.LENGTH_SHORT).show();
                        if (listener != null) {
                            listener.onStatusChanged();
                        }
                    } else {
                        Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(context, "Failed to activate product", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private class DeactivateProductTask extends AsyncTask<Void, Void, String> {
        private int productId;

        DeactivateProductTask(int productId) {
            this.productId = productId;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/deactivate_product.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject jsonParam = new JSONObject();
                jsonParam.put("product_id", productId);

                OutputStream os = conn.getOutputStream();
                os.write(jsonParam.toString().getBytes("UTF-8"));
                os.flush();
                os.close();

                // Read the response
                java.io.InputStream in = conn.getInputStream();
                StringBuilder sb = new StringBuilder();
                int ch;
                while ((ch = in.read()) != -1) sb.append((char) ch);
                in.close();
                
                return sb.toString();
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result.startsWith("error")) {
                Toast.makeText(context, "Failed to deactivate product", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    JSONObject obj = new JSONObject(result);
                    if (obj.getBoolean("success")) {
                        Toast.makeText(context, "Product deactivated successfully", Toast.LENGTH_SHORT).show();
                        if (listener != null) {
                            listener.onStatusChanged();
                        }
                    } else {
                        Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(context, "Failed to deactivate product", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, price, stock, status;
        ImageButton editButton;
        Button statusButton;

        ViewHolder(View v) {
            super(v);
            image = v.findViewById(R.id.product_image);
            name = v.findViewById(R.id.product_name);
            price = v.findViewById(R.id.product_price);
            stock = v.findViewById(R.id.product_stock);
            status = v.findViewById(R.id.product_status);
            editButton = v.findViewById(R.id.edit_button);
            statusButton = v.findViewById(R.id.status_button);
        }
    }
}
