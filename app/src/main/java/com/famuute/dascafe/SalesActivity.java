package com.famuute.dascafe;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.View;
import com.famuute.dascafe.adapter.SalesAdapter;
import com.famuute.dascafe.model.Order;
import com.famuute.dascafe.model.OrderDetailsResponse;
import com.famuute.dascafe.model.OrderItem;
import com.famuute.dascafe.model.Pagination;
import com.famuute.dascafe.model.SalesResponse;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class SalesActivity extends AppCompatActivity implements SalesAdapter.OnOrderClickListener {

    private static final String TAG = "SalesActivity";

    private RecyclerView salesRecyclerView;
    private EditText searchEditText;
    private TextView startDateText, endDateText, totalSalesText, pageInfoText;
    private Button loadMoreButton;
    private ImageButton menuButton;
    private DrawerLayout drawerLayout;

    private SalesAdapter adapter;
    private List<Order> ordersList = new ArrayList<>();

    private String startDate, endDate, currentSearch = "";
    private int currentPage = 1;
    private boolean hasNextPage = false;
    private Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales);

        // Setup sidebar navigation
        drawerLayout = findViewById(R.id.drawer_layout);
        setupSidebarButtons();

        initializeViews();
        setupDatePickers();
        setupRecyclerView();
        setupSearch();

        // Set default date range (last 30 days)
        Calendar calendar = Calendar.getInstance();
        endDate = formatDate(calendar);
        calendar.add(Calendar.DAY_OF_MONTH, -30);
        startDate = formatDate(calendar);

        updateDateTexts();
        loadSales(false);
    }

    private void initializeViews() {
        salesRecyclerView = findViewById(R.id.sales_recycler_view);
        searchEditText = findViewById(R.id.search_edit_text);
        startDateText = findViewById(R.id.start_date_text);
        endDateText = findViewById(R.id.end_date_text);
        totalSalesText = findViewById(R.id.total_sales_text);
        pageInfoText = findViewById(R.id.page_info_text);
        loadMoreButton = findViewById(R.id.load_more_button);
        menuButton = findViewById(R.id.menu_button);

        menuButton.setOnClickListener(v -> {
            if (drawerLayout != null) {
                drawerLayout.openDrawer(findViewById(R.id.sidebar));
            }
        });
        loadMoreButton.setOnClickListener(v -> loadNextPage());
    }

    private void setupDatePickers() {
        startDateText.setOnClickListener(v -> showDatePicker(true));
        endDateText.setOnClickListener(v -> showDatePicker(false));
    }

    private void setupRecyclerView() {
        adapter = new SalesAdapter(this, ordersList, this);
        salesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        salesRecyclerView.setAdapter(adapter);
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearch = s.toString().trim();
                resetAndSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    String selectedDate = formatDate(calendar);

                    if (isStartDate) {
                        startDate = selectedDate;
                    } else {
                        endDate = selectedDate;
                    }

                    updateDateTexts();
                    resetAndSearch();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateDateTexts() {
        startDateText.setText(startDate);
        endDateText.setText(endDate);
    }

    private String formatDate(Calendar calendar) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return format.format(calendar.getTime());
    }

    private void resetAndSearch() {
        currentPage = 1;
        ordersList.clear();
        loadSales(false);
    }

    private void loadNextPage() {
        if (hasNextPage) {
            currentPage++;
            loadSales(true);
        }
    }

    private void loadSales(boolean appendData) {
        new LoadSalesTask(appendData).execute();
    }

    @Override
    public void onOrderClick(Order order) {
        new LoadOrderDetailsTask().execute(String.valueOf(order.getId()));
    }

    private void showOrderDetails(Order order) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Order #" + order.getId() + " - " + order.getStaffName());

        StringBuilder details = new StringBuilder();

        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (OrderItem item : order.getItems()) {
                details.append(item.getProductName())
                        .append("\n")
                        .append(item.getQuantity())
                        .append(" × Rp ")
                        .append(String.format("%,.0f", item.getPrice()))
                        .append(" = Rp ")
                        .append(String.format("%,.0f", item.getSubtotal()))
                        .append("\n\n");
            }

            details.append("Total: Rp ")
                    .append(String.format("%,.0f", order.getTotalAmount()));
        } else {
            details.append("No items found for this order.");
        }

        builder.setMessage(details.toString());
        builder.setPositiveButton("Close", null);
        builder.show();
    }

    private class LoadSalesTask extends AsyncTask<Void, Void, String> {
        private boolean appendData;

        public LoadSalesTask(boolean appendData) {
            this.appendData = appendData;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                StringBuilder urlBuilder = new StringBuilder();
                urlBuilder.append("https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/get_sales.php?");
                urlBuilder.append("start_date=").append(URLEncoder.encode(startDate, "UTF-8"));
                urlBuilder.append("&end_date=").append(URLEncoder.encode(endDate, "UTF-8"));
                urlBuilder.append("&page=").append(currentPage);
                urlBuilder.append("&limit=10");

                if (!currentSearch.isEmpty()) {
                    urlBuilder.append("&search=").append(URLEncoder.encode(currentSearch, "UTF-8"));
                }

                String finalUrl = urlBuilder.toString();
                Log.d(TAG, "Making request to: " + finalUrl);

                URL url = new URL(finalUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "Response code: " + responseCode);

                InputStream in = conn.getInputStream();
                StringBuilder result = new StringBuilder();
                int ch;
                while ((ch = in.read()) != -1) {
                    result.append((char) ch);
                }

                return result.toString();
            } catch (Exception e) {
                Log.e(TAG, "Network error: " + e.getMessage(), e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Log.d(TAG, "Raw response: " + result);

            if (result == null) {
                Toast.makeText(SalesActivity.this, "Failed to load sales data", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if response is empty or invalid
            if (result.trim().isEmpty()) {
                Log.e(TAG, "Empty response received");
                Toast.makeText(SalesActivity.this, "Empty response from server", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                // Try to parse as JSON first to check if it's valid
                JSONObject testJson = new JSONObject(result);
                Log.d(TAG, "JSON is valid");

                SalesResponse response = gson.fromJson(result, SalesResponse.class);
                Log.d(TAG, "Gson parsing successful");

                if (response == null) {
                    Log.e(TAG, "SalesResponse object is null after parsing");
                    Toast.makeText(SalesActivity.this, "Invalid response format", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (response.isSuccess()) {
                    Log.d(TAG, "Response indicates success");

                    if (!appendData) {
                        ordersList.clear();
                    }

                    if (response.getData() != null) {
                        Log.d(TAG, "Adding " + response.getData().size() + " orders to list");
                        ordersList.addAll(response.getData());
                    } else {
                        Log.w(TAG, "Response data is null");
                    }

                    adapter.notifyDataSetChanged();

                    // Update pagination info
                    Pagination pagination = response.getPagination();
                    if (pagination != null) {
                        hasNextPage = pagination.isHasNext();
                        loadMoreButton.setVisibility(hasNextPage ? android.view.View.VISIBLE : android.view.View.GONE);

                        pageInfoText.setText(String.format(Locale.getDefault(),
                                "Page %d of %d (%d orders)",
                                pagination.getCurrentPage(),
                                pagination.getTotalPages(),
                                pagination.getTotalOrders()));

                        Log.d(TAG, "Pagination updated - Page: " + pagination.getCurrentPage() + "/" + pagination.getTotalPages());
                    } else {
                        Log.w(TAG, "Pagination is null");
                    }

                    // Update total sales
                    totalSalesText.setText(String.format("Total: Rp %,.0f", response.getTotalSales()));
                    Log.d(TAG, "Total sales: " + response.getTotalSales());

                } else {
                    Log.e(TAG, "Response indicates failure");
                    Toast.makeText(SalesActivity.this, "Failed to load sales", Toast.LENGTH_SHORT).show();
                }
            } catch (JsonSyntaxException e) {
                Log.e(TAG, "Gson JSON syntax error: " + e.getMessage(), e);
                Toast.makeText(SalesActivity.this, "JSON syntax error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            } catch (org.json.JSONException e) {
                Log.e(TAG, "Invalid JSON format: " + e.getMessage(), e);
                Toast.makeText(SalesActivity.this, "Invalid JSON: " + e.getMessage(), Toast.LENGTH_LONG).show();
            } catch (IllegalStateException e) {
                Log.e(TAG, "IllegalStateException: " + e.getMessage(), e);
                Log.e(TAG, "Response content: " + result);
                Toast.makeText(SalesActivity.this, "State error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Log.e(TAG, "Unexpected error: " + e.getMessage(), e);
                Toast.makeText(SalesActivity.this, "Parse error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private class LoadOrderDetailsTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                String orderId = params[0];
                String urlString = "https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/get_order_details.php?order_id=" + orderId;

                Log.d(TAG, "Loading order details for ID: " + orderId);
                Log.d(TAG, "Order details URL: " + urlString);

                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                InputStream in = conn.getInputStream();
                StringBuilder result = new StringBuilder();
                int ch;
                while ((ch = in.read()) != -1) {
                    result.append((char) ch);
                }

                return result.toString();
            } catch (Exception e) {
                Log.e(TAG, "Order details network error: " + e.getMessage(), e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Log.d(TAG, "Order details response: " + result);

            if (result == null) {
                Toast.makeText(SalesActivity.this, "Failed to load order details", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                OrderDetailsResponse response = gson.fromJson(result, OrderDetailsResponse.class);

                if (response != null && response.isSuccess() && response.getOrder() != null) {
                    showOrderDetails(response.getOrder());
                } else {
                    String message = (response != null && response.getMessage() != null) ?
                            response.getMessage() : "Failed to load order details";
                    Toast.makeText(SalesActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Log.e(TAG, "Order details parse error: " + e.getMessage(), e);
                Toast.makeText(SalesActivity.this, "Parse error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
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
                    startActivity(new Intent(this, MainActivity.class));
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
}