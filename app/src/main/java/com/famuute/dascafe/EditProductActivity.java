package com.famuute.dascafe;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class EditProductActivity extends AppCompatActivity {

    private EditText nameField, priceField, stockField;
    private Button saveButton, deleteButton;
    private ImageButton backButton;

    private int productId = -1;
    private boolean isEditing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_product_activity);

        nameField = findViewById(R.id.name_field);
        priceField = findViewById(R.id.price_field);
        stockField = findViewById(R.id.stock_field);
        saveButton = findViewById(R.id.save_button);
        deleteButton = findViewById(R.id.delete_button);
        backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());

        // Get data from intent
        productId = getIntent().getIntExtra("product_id", -1);
        if (productId != -1) {
            isEditing = true;
            nameField.setText(getIntent().getStringExtra("name"));
            priceField.setText(String.valueOf(getIntent().getDoubleExtra("price", 0)));
            stockField.setText(String.valueOf(getIntent().getIntExtra("stock", 0)));
            deleteButton.setVisibility(android.view.View.VISIBLE);
        } else {
            deleteButton.setVisibility(android.view.View.GONE);
        }

        saveButton.setOnClickListener(v -> saveProduct());
        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    private void saveProduct() {
        String name = nameField.getText().toString().trim();
        String priceStr = priceField.getText().toString();
        String stockStr = stockField.getText().toString();

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        int stock = Integer.parseInt(stockStr);

        JSONObject json = new JSONObject();
        try {
            json.put("name", name);
            json.put("price", price);
            json.put("stock_quantity", stock);
            if (isEditing) {
                json.put("id", productId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        new SaveProductTask().execute(json.toString());
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete this product?")
                .setPositiveButton("Yes", (d, w) -> new DeleteProductTask().execute())
                .setNegativeButton("No", null)
                .show();
    }

    class SaveProductTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... strings) {
            try {
                String endpoint = isEditing ? "update_product.php" : "create_product.php";
                URL url = new URL("https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/" + endpoint);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                os.write(strings[0].getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    return new java.util.Scanner(conn.getInputStream()).useDelimiter("\\A").next();
                } else {
                    return "error";
                }
            } catch (Exception e) {
                return "exception: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result.contains("success")) {
                Toast.makeText(EditProductActivity.this, "Product saved!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
            } else {
                Toast.makeText(EditProductActivity.this, "Failed to save", Toast.LENGTH_SHORT).show();
            }
        }
    }

    class DeleteProductTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/delete_product.php?id=" + productId);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    return new java.util.Scanner(conn.getInputStream()).useDelimiter("\\A").next();
                } else {
                    return "error";
                }
            } catch (Exception e) {
                return "exception";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result.contains("success")) {
                Toast.makeText(EditProductActivity.this, "Deleted!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(EditProductActivity.this, "Failed", Toast.LENGTH_SHORT).show();
            }
        }
    }
}