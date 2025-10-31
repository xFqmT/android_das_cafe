package com.famuute.dascafe;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.Glide;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.famuute.dascafe.adapter.ProductAdapterAdmin;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ProductsActivity extends AppCompatActivity implements ProductAdapterAdmin.OnProductEditListener {

    private RecyclerView productsRecycler;
    private ProductAdapterAdmin adapter;
    private EditText searchBar;
    private DrawerLayout drawerLayout;
    
    // Image handling
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri selectedImageUri;
    private ImageView currentImagePreview;
    private Button currentRemoveImageButton;
    private List<MainActivity.Product> productList = new ArrayList<>();
    private List<MainActivity.Product> filteredList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.products_activity);

        // Setup sidebar navigation
        drawerLayout = findViewById(R.id.drawer_layout);
        setupSidebarButtons();

        productsRecycler = findViewById(R.id.products_recycler);
        searchBar = findViewById(R.id.search_bar);
        Button addButton = findViewById(R.id.add_product_button);
        ImageButton menuButton = findViewById(R.id.menu_button);

        productsRecycler.setLayoutManager(new LinearLayoutManager(this));

        new LoadProductsTask().execute();

        // Menu button to open sidebar
        menuButton.setOnClickListener(v -> {
            if (drawerLayout != null) {
                drawerLayout.openDrawer(findViewById(R.id.sidebar));
            }
        });

        // Add new product
        addButton.setOnClickListener(v -> showAddProductDialog());

        // Search
        searchBar.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void filterProducts(String query) {
        filteredList.clear();
        for (MainActivity.Product p : productList) {
            if (p.name.toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(p);
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        } else {
            adapter = new ProductAdapterAdmin(
                    ProductsActivity.this,
                    filteredList,
                    this
            );
            productsRecycler.setAdapter(adapter);
        }
    }

    private void openEditDialog(MainActivity.Product product) {
        Intent intent = new Intent(this, EditProductActivity.class);
        if (product != null) {
            intent.putExtra("product_id", product.id);
            intent.putExtra("name", product.name);
            intent.putExtra("price", product.price);
            intent.putExtra("stock", product.stock);
            intent.putExtra("image", product.imageUrl);
        }
        startActivity(intent);
    }

    class LoadProductsTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/get_products.php?show_all=1");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                InputStream in = conn.getInputStream();
                StringBuilder sb = new StringBuilder();
                int ch;
                while ((ch = in.read()) != -1) sb.append((char) ch);
                return sb.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null) {
                Toast.makeText(ProductsActivity.this, "Failed to load products", Toast.LENGTH_LONG).show();
                return;
            }
            try {
                JSONArray products = new JSONArray(result);
                productList.clear();
                for (int i = 0; i < products.length(); i++) {
                    JSONObject obj = products.getJSONObject(i);
                    int id = obj.getInt("id");
                    String name = obj.getString("name");
                    double price = obj.getDouble("price");
                    int stock = obj.getInt("stock_quantity");
                    String imageUrl = obj.optString("image_url", null);
                    boolean isActive = obj.getBoolean("is_active");

                    MainActivity.Product p = new MainActivity.Product(id, name, price, stock, imageUrl, isActive);
                    productList.add(p);
                }
                filteredList.clear();
                filteredList.addAll(productList);

                adapter = new ProductAdapterAdmin(ProductsActivity.this, filteredList, ProductsActivity.this);
                productsRecycler.setAdapter(adapter);

            } catch (Exception e) {
                Toast.makeText(ProductsActivity.this, "Parse error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        new LoadProductsTask().execute();
    }

    private void setupSidebarButtons() {
        try {
            // Get user role
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            String userRole = prefs.getString("user_role", "staff");
            
            // Setup sidebar buttons
            Button posBtn = findViewById(R.id.sidebar_pos);
            Button productsBtn = findViewById(R.id.sidebar_products);
            Button salesBtn = findViewById(R.id.sidebar_sales);
            Button reportsBtn = findViewById(R.id.sidebar_reports);
            Button inventoryBtn = findViewById(R.id.sidebar_inventory);
            Button logoutBtn = findViewById(R.id.sidebar_logout);

            // Hide admin-only buttons for staff
            if (!"admin".equals(userRole)) {
                if (productsBtn != null) productsBtn.setVisibility(View.GONE);
                if (inventoryBtn != null) inventoryBtn.setVisibility(View.GONE);
            } else {
                if (productsBtn != null) productsBtn.setVisibility(View.VISIBLE);
                if (inventoryBtn != null) inventoryBtn.setVisibility(View.VISIBLE);
            }

            // Set click listeners
            if (posBtn != null) {
                posBtn.setOnClickListener(v -> {
                    startActivity(new Intent(this, MainActivity.class));
                    if (drawerLayout != null) drawerLayout.closeDrawers();
                });
            }

            if (productsBtn != null) {
                productsBtn.setOnClickListener(v -> {
                    if (drawerLayout != null) drawerLayout.closeDrawers();
                });
            }

            if (salesBtn != null) {
                salesBtn.setOnClickListener(v -> {
                    startActivity(new Intent(this, SalesActivity.class));
                    if (drawerLayout != null) drawerLayout.closeDrawers();
                });
            }

            if (reportsBtn != null) {
                reportsBtn.setOnClickListener(v -> {
                    startActivity(new Intent(this, ReportsActivity.class));
                    if (drawerLayout != null) drawerLayout.closeDrawers();
                });
            }

            if (inventoryBtn != null) {
                inventoryBtn.setOnClickListener(v -> {
                    startActivity(new Intent(this, InventoryActivity.class));
                    if (drawerLayout != null) drawerLayout.closeDrawers();
                });
            }

            if (logoutBtn != null) {
                logoutBtn.setOnClickListener(v -> {
                    SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
                    preferences.edit().clear().apply();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                });
            }
        } catch (Exception e) {
            // Ignore sidebar setup errors
        }
    }

    private void showAddProductDialog() {
        showProductDialog(null, false);
    }

    private void showEditProductDialog(MainActivity.Product product) {
        showProductDialog(product, true);
    }

    private void showProductDialog(MainActivity.Product product, boolean isEdit) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_product, null);
        
        TextView titleText = dialogView.findViewById(R.id.dialog_title);
        EditText nameInput = dialogView.findViewById(R.id.product_name_input);
        EditText priceInput = dialogView.findViewById(R.id.product_price_input);
        EditText stockInput = dialogView.findViewById(R.id.product_stock_input);
        EditText descriptionInput = dialogView.findViewById(R.id.product_description_input);
        ImageView imagePreview = dialogView.findViewById(R.id.product_image_preview);
        Button selectImageButton = dialogView.findViewById(R.id.select_image_button);
        Button removeImageButton = dialogView.findViewById(R.id.remove_image_button);
        Button cancelButton = dialogView.findViewById(R.id.cancel_button);
        Button saveButton = dialogView.findViewById(R.id.save_button);
        
        // Set current references for image handling
        currentImagePreview = imagePreview;
        currentRemoveImageButton = removeImageButton;
        selectedImageUri = null;

        if (isEdit && product != null) {
            titleText.setText("Edit Product: " + product.getName());
            nameInput.setText(product.getName());
            priceInput.setText(String.valueOf(product.getPrice()));
            stockInput.setText(String.valueOf(product.stock));
            saveButton.setText("Update Product");
            
            // Load existing image if available
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(this)
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .into(imagePreview);
                removeImageButton.setVisibility(View.VISIBLE);
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        // Image selection button
        selectImageButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });

        // Remove image button
        removeImageButton.setOnClickListener(v -> {
            selectedImageUri = null;
            imagePreview.setImageResource(R.drawable.ic_image_placeholder);
            removeImageButton.setVisibility(View.GONE);
        });

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        saveButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String priceStr = priceInput.getText().toString().trim();
            String stockStr = stockInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();

            if (validateProductForm(name, priceStr, stockStr)) {
                double price = Double.parseDouble(priceStr);
                int stock = Integer.parseInt(stockStr);

                if (isEdit && product != null) {
                    // Update existing product
                    new UpdateProductTask(product.id, name, description, price, stock, selectedImageUri).execute();
                } else {
                    // Create new product
                    new CreateProductTask(name, description, price, stock, selectedImageUri).execute();
                }
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            if (selectedImageUri != null && currentImagePreview != null) {
                // Load selected image into preview
                Glide.with(this)
                    .load(selectedImageUri)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .into(currentImagePreview);
                
                if (currentRemoveImageButton != null) {
                    currentRemoveImageButton.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private boolean validateProductForm(String name, String price, String stock) {
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Please enter product name", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(price)) {
            Toast.makeText(this, "Please enter price", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(stock)) {
            Toast.makeText(this, "Please enter stock", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            Double.parseDouble(price);
            Integer.parseInt(stock);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    // Helper methods for multipart form data
    private void addFormField(DataOutputStream dos, String boundary, String name, String value) throws Exception {
        dos.writeBytes("--" + boundary + "\r\n");
        dos.writeBytes("Content-Disposition: form-data; name=\"" + name + "\"\r\n");
        dos.writeBytes("\r\n");
        dos.writeBytes(value + "\r\n");
    }

    private void addFileField(DataOutputStream dos, String boundary, String fieldName, Uri fileUri) throws Exception {
        String fileName = getFileName(fileUri);
        String mimeType = getContentResolver().getType(fileUri);
        if (mimeType == null) mimeType = "image/jpeg";

        dos.writeBytes("--" + boundary + "\r\n");
        dos.writeBytes("Content-Disposition: form-data; name=\"" + fieldName + "\"; filename=\"" + fileName + "\"\r\n");
        dos.writeBytes("Content-Type: " + mimeType + "\r\n");
        dos.writeBytes("\r\n");

        InputStream fileInputStream = getContentResolver().openInputStream(fileUri);
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = fileInputStream.read(buffer)) != -1) {
            dos.write(buffer, 0, bytesRead);
        }
        fileInputStream.close();
        dos.writeBytes("\r\n");
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    int columnIndex = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                    if (columnIndex >= 0) {
                        result = cursor.getString(columnIndex);
                    }
                }
            } finally {
                if (cursor != null) cursor.close();
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result != null ? result : "image.jpg";
    }

    // AsyncTask for creating new product
    private class CreateProductTask extends AsyncTask<Void, Void, String> {
        private String name;
        private String description;
        private double price;
        private int stock;
        private Uri imageUri;

        public CreateProductTask(String name, String description, double price, int stock, Uri imageUri) {
            this.name = name;
            this.description = description;
            this.price = price;
            this.stock = stock;
            this.imageUri = imageUri;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/create_product.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                
                String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                conn.setDoOutput(true);
                conn.setDoInput(true);

                DataOutputStream dos = new DataOutputStream(conn.getOutputStream());
                
                // Add text fields
                addFormField(dos, boundary, "name", name);
                addFormField(dos, boundary, "description", description != null ? description : "");
                addFormField(dos, boundary, "price", String.valueOf(price));
                addFormField(dos, boundary, "stock_quantity", String.valueOf(stock));
                
                // Add image file if selected
                if (imageUri != null) {
                    addFileField(dos, boundary, "image", imageUri);
                }
                
                // End boundary
                dos.writeBytes("--" + boundary + "--\r\n");
                dos.flush();
                dos.close();

                InputStream is = conn.getInputStream();
                java.util.Scanner scanner = new java.util.Scanner(is).useDelimiter("\\A");
                return scanner.hasNext() ? scanner.next() : "";
            } catch (Exception e) {
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject response = new JSONObject(result);
                if (response.getBoolean("success")) {
                    Toast.makeText(ProductsActivity.this, "Product created successfully", Toast.LENGTH_SHORT).show();
                    new LoadProductsTask().execute(); // Refresh list
                } else {
                    Toast.makeText(ProductsActivity.this, "Error: " + response.getString("message"), Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(ProductsActivity.this, "Error creating product", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // AsyncTask for updating product
    private class UpdateProductTask extends AsyncTask<Void, Void, String> {
        private int id;
        private String name;
        private String description;
        private double price;
        private int stock;
        private Uri imageUri;

        public UpdateProductTask(int id, String name, String description, double price, int stock, Uri imageUri) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.price = price;
            this.stock = stock;
            this.imageUri = imageUri;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/update_product.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                
                String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                conn.setDoOutput(true);
                conn.setDoInput(true);

                DataOutputStream dos = new DataOutputStream(conn.getOutputStream());
                
                // Add text fields
                addFormField(dos, boundary, "id", String.valueOf(id));
                addFormField(dos, boundary, "name", name);
                addFormField(dos, boundary, "description", description != null ? description : "");
                addFormField(dos, boundary, "price", String.valueOf(price));
                addFormField(dos, boundary, "stock_quantity", String.valueOf(stock));
                
                // Add image file if selected
                if (imageUri != null) {
                    addFileField(dos, boundary, "image", imageUri);
                }
                
                // End boundary
                dos.writeBytes("--" + boundary + "--\r\n");
                dos.flush();
                dos.close();

                InputStream is = conn.getInputStream();
                java.util.Scanner scanner = new java.util.Scanner(is).useDelimiter("\\A");
                return scanner.hasNext() ? scanner.next() : "";
            } catch (Exception e) {
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject response = new JSONObject(result);
                if (response.getBoolean("success")) {
                    Toast.makeText(ProductsActivity.this, "Product updated successfully", Toast.LENGTH_SHORT).show();
                    new LoadProductsTask().execute(); // Refresh list
                } else {
                    Toast.makeText(ProductsActivity.this, "Error: " + response.getString("message"), Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(ProductsActivity.this, "Error updating product", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Interface methods for ProductAdapterAdmin.OnProductEditListener
    @Override
    public void onEdit(MainActivity.Product product) {
        openEditDialog(product);
    }

    @Override
    public void onStatusChanged() {
        new LoadProductsTask().execute(); // Refresh the list
    }
}