package com.famuute.dascafe;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.famuute.dascafe.adapter.ProductAdapter;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private RecyclerView productsRecycler;
    private EditText searchBar;
    private TextView totalText;
    private TextView cartItems;
    private Button processPaymentButton;
    private ImageButton menuButton;
    private LinearLayout cartLayout;
    private DrawerLayout drawerLayout;
    private RelativeLayout cartIconContainer;
    private ScrollView cartContainer;
    private TextView cartBadge;
    private Spinner paymentMethodSpinner;
    private boolean isCartVisible = false;

    private double total = 0.0;
    private HashMap<Integer, Integer> cart = new HashMap<>();
    private ArrayList<Product> productList = new ArrayList<>();
    private ArrayList<Product> filteredList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup sidebar navigation
        drawerLayout = findViewById(R.id.drawer_layout);
        setupSidebarButtons();
        
        // Prevent interaction when sidebar is open
        drawerLayout.addDrawerListener(new DrawerLayout.DrawerListener() {
            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {}
            
            @Override
            public void onDrawerOpened(View drawerView) {
                // Disable main content interaction
                findViewById(R.id.products_recycler).setEnabled(false);
                findViewById(R.id.process_payment_button).setEnabled(false);
            }
            
            @Override
            public void onDrawerClosed(View drawerView) {
                // Re-enable main content interaction
                findViewById(R.id.products_recycler).setEnabled(true);
                findViewById(R.id.process_payment_button).setEnabled(true);
            }
            
            @Override
            public void onDrawerStateChanged(int newState) {}
        });

        // Find views
        productsRecycler = findViewById(R.id.products_recycler);
        searchBar = findViewById(R.id.search_bar);
        totalText = findViewById(R.id.total_text);
        cartItems = findViewById(R.id.cart_items);
        cartLayout = findViewById(R.id.cart_layout);
        processPaymentButton = findViewById(R.id.process_payment_button);
        menuButton = findViewById(R.id.menu_button);
        cartIconContainer = findViewById(R.id.cart_icon_container);
        cartContainer = findViewById(R.id.cart_container);
        cartBadge = findViewById(R.id.cart_badge);
        paymentMethodSpinner = findViewById(R.id.payment_method_spinner);

        // Setup payment method spinner
        setupPaymentMethodSpinner();

        productsRecycler.setLayoutManager(new LinearLayoutManager(this));

        new LoadProductsTask().execute();

        searchBar.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        processPaymentButton.setOnClickListener(v -> processPayment());

        menuButton.setOnClickListener(v -> {
            if (drawerLayout != null) {
                drawerLayout.openDrawer(findViewById(R.id.sidebar));
            }
        });

        // Cart icon click listener
        cartIconContainer.setOnClickListener(v -> toggleCart());
    }

    private void setupPaymentMethodSpinner() {
        String[] paymentMethods = {"Cash", "Transfer", "Card"};
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, paymentMethods) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(Color.BLACK);
                textView.setTextSize(16);
                textView.setPadding(12, 12, 12, 12);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(Color.BLACK);
                textView.setTextSize(16);
                textView.setPadding(16, 16, 16, 16);
                textView.setBackgroundColor(Color.WHITE);
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        paymentMethodSpinner.setAdapter(adapter);
    }

    private void toggleCart() {
        if (isCartVisible) {
            cartContainer.setVisibility(View.GONE);
            isCartVisible = false;
        } else {
            cartContainer.setVisibility(View.VISIBLE);
            isCartVisible = true;
        }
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
                    if (drawerLayout != null) drawerLayout.closeDrawers();
                });
            }

            if (productsBtn != null) {
                productsBtn.setOnClickListener(v -> {
                    startActivity(new Intent(this, ProductsActivity.class));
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
                logoutBtn.setOnClickListener(v -> logout());
            }
        } catch (Exception e) {
            // Ignore sidebar setup errors
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh products when returning to POS (e.g., after deactivating products)
        new LoadProductsTask().execute();
    }
    
    private void logout() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        prefs.edit().clear().apply();
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }

    private void processPayment() {
        if (cart.isEmpty()) {
            Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String selectedMethod = paymentMethodSpinner.getSelectedItem().toString().toLowerCase().replace(" ", "_");
        processPaymentWithMethod(selectedMethod);
    }

    private void processPaymentWithMethod(String method) {
        JSONObject orderJson = new JSONObject();
        try {
            orderJson.put("user_id", 1);
            orderJson.put("total_amount", total);
            orderJson.put("payment_method", method);

            JSONArray items = new JSONArray();
            for (Integer productId : cart.keySet()) {
                for (Product p : productList) {
                    if (p.id == productId) {
                        JSONObject item = new JSONObject();
                        item.put("id", p.id);
                        item.put("name", p.name);
                        item.put("price", p.price);
                        item.put("quantity", cart.get(p.id));
                        items.put(item);
                        break;
                    }
                }
            }
            orderJson.put("items", items);
            new SendOrderTask().execute(orderJson.toString());

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void resetCart() {
        cart.clear();
        total = 0.0;
        updateTotal();
        updateCartDisplay();
        new LoadProductsTask().execute();
    }

    private void updateTotal() {
        totalText.setText("Total: Rp " + String.format("%,.0f", total));
    }

    private void updateCartDisplay() {
        LinearLayout cartLayout = findViewById(R.id.cart_layout);
        cartLayout.removeAllViews();

        // Calculate total items in cart
        int totalItems = 0;
        for (Integer qty : cart.values()) {
            totalItems += qty;
        }

        // Update badge
        if (totalItems > 0) {
            cartBadge.setText(String.valueOf(totalItems));
            cartBadge.setVisibility(View.VISIBLE);
        } else {
            cartBadge.setVisibility(View.GONE);
        }

        if (cart.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Empty");
            empty.setTextColor(0xFF999999);
            empty.setGravity(android.view.Gravity.CENTER);
            empty.setPadding(0, 16, 0, 16);
            cartLayout.addView(empty);
            return;
        }

        for (Integer id : cart.keySet()) {
            for (Product p : productList) {
                if (p.id == id) {
                    addCartItemToLayout(cartLayout, p, cart.get(p.id));
                    break;
                }
            }
        }
    }

    private void addCartItemToLayout(LinearLayout layout, Product p, int qty) {
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.HORIZONTAL);
        itemLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
        itemLayout.setPadding(8, 4, 8, 4);
        itemLayout.setBackground(getResources().getDrawable(R.drawable.rounded_white));
        LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        itemParams.setMargins(0, 4, 0, 4);
        itemLayout.setLayoutParams(itemParams);

        TextView name = new TextView(this);
        name.setText(p.name);
        name.setTextColor(0xFF7A5B5B);
        name.setTextSize(14);
        name.setPadding(8, 0, 8, 0);
        name.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Button minus = new Button(this);
        minus.setText("−");
        minus.setTextSize(18);
        minus.setTextColor(0xFFFFFFFF);
        minus.setTypeface(null, android.graphics.Typeface.BOLD);
        minus.setBackground(getResources().getDrawable(R.drawable.small_rounded_button));
        minus.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams minusParams = new LinearLayout.LayoutParams(64, 64);
        minus.setLayoutParams(minusParams);
        minus.setOnClickListener(v -> {
            if (qty > 1) {
                cart.put(p.id, qty - 1);
                total -= p.price;
            } else {
                cart.remove(p.id);
                total -= p.price;
            }
            updateTotal();
            updateCartDisplay();
        });

        TextView quantity = new TextView(this);
        quantity.setText(String.valueOf(qty));
        quantity.setPadding(12, 0, 12, 0);
        quantity.setTextColor(0xFF7A5B5B);
        quantity.setTextSize(16);
        quantity.setTypeface(null, android.graphics.Typeface.BOLD);
        quantity.setGravity(android.view.Gravity.CENTER);

        Button plus = new Button(this);
        plus.setText("+");
        plus.setTextSize(18);
        plus.setTextColor(0xFFFFFFFF);
        plus.setTypeface(null, android.graphics.Typeface.BOLD);
        plus.setBackground(getResources().getDrawable(R.drawable.small_rounded_button));
        plus.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams plusParams = new LinearLayout.LayoutParams(64, 64);
        plus.setLayoutParams(plusParams);
        plus.setOnClickListener(v -> {
            cart.put(p.id, qty + 1);
            total += p.price;
            updateTotal();
            updateCartDisplay();
        });

        itemLayout.addView(name);
        itemLayout.addView(minus);
        itemLayout.addView(quantity);
        itemLayout.addView(plus);
        layout.addView(itemLayout);
    }

    private void filterProducts(String query) {
        filteredList.clear();
        for (Product p : productList) {
            if (p.isActive && p.name.toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(p);
            }
        }
        ProductAdapter adapter = new ProductAdapter(MainActivity.this, filteredList, product -> {
            if (product.stock > 0) {
                cart.put(product.id, cart.getOrDefault(product.id, 0) + 1);
                total += product.price;
                updateTotal();
                updateCartDisplay();
            }
        });
        productsRecycler.setAdapter(adapter);
    }

    class LoadProductsTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/get_products.php");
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
                Toast.makeText(MainActivity.this, "Failed to load products", Toast.LENGTH_LONG).show();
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
                    String image = obj.optString("image", "");
                    String imageUrl = obj.optString("image_url", null);
                    Product p = new Product(id, name, price, stock, imageUrl);
                    productList.add(p);
                }
                filterProducts("");
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "Parse error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    class SendOrderTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... strings) {
            String jsonData = strings[0];
            try {
                URL url = new URL("https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/create_order.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                byte[] input = jsonData.getBytes("UTF-8");
                try (java.io.OutputStream os = conn.getOutputStream()) {
                    os.write(input, 0, input.length);
                }
                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    try (InputStream in = conn.getInputStream()) {
                        return new java.util.Scanner(in).useDelimiter("\\A").next();
                    }
                } else {
                    return "error";
                }
            } catch (Exception e) {
                return "exception: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null && result.contains("\"success\":true")) {
                Toast.makeText(MainActivity.this, "Sale completed successfully!", Toast.LENGTH_SHORT).show();
                resetCart();
            } else {
                Toast.makeText(MainActivity.this, "Failed to complete sale", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public static class Product {
        public int id, stock;
        public String name;
        public double price;
        public String imageUrl;
        public boolean isActive;

        public Product(int id, String name, double price, int stock, String imageUrl) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.stock = stock;
            this.imageUrl = imageUrl;
            this.isActive = true; // Default for POS view
        }

        public Product(int id, String name, double price, int stock, String imageUrl, boolean isActive) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.stock = stock;
            this.imageUrl = imageUrl;
            this.isActive = isActive;
        }

        public String getName() { return name; }
        public double getPrice() { return price; }
        public String getImageUrl() { return imageUrl; }
    }
}