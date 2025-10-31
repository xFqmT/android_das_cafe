package com.famuute.dascafe;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.famuute.dascafe.adapter.*;
import com.famuute.dascafe.model.*;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private static final String TAG = "ReportsActivity";
    private static final String BASE_URL = "https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/";

    // UI Components
    private ImageButton menuButton;
    private Spinner periodFilterSpinner;
    private DrawerLayout drawerLayout;
    private TextView dateRangeText, totalSalesText, totalOrdersText, avgOrderValueText;
    
    // RecyclerViews
    private RecyclerView topProductsRecycler, staffPerformanceRecycler;
    private RecyclerView ingredientUsageRecycler, lowStockRecycler;
    
    // Adapters
    private TopProductsAdapter topProductsAdapter;
    private StaffPerformanceAdapter staffPerformanceAdapter;
    private IngredientUsageAdapter ingredientUsageAdapter;
    private LowStockAdapter lowStockAdapter;
    
    // Data Lists
    private List<TopProduct> topProductsList = new ArrayList<>();
    private List<StaffPerformance> staffPerformanceList = new ArrayList<>();
    private List<IngredientUsage> ingredientUsageList = new ArrayList<>();
    private List<LowStockAlert> lowStockAlertList = new ArrayList<>();
    
    // Date range
    private String startDate, endDate;
    private String[] periods = {"Today", "This Week", "This Month", "Custom"};
    private int selectedPeriodIndex = 0; // Default to "Today"
    
    private Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        // Setup sidebar navigation
        drawerLayout = findViewById(R.id.drawer_layout);
        setupSidebarButtons();

        initializeViews();
        setupPeriodFilter();
        setupRecyclerViews();
        
        // Set default period to "Today"
        setDateRange(0);
        loadAllReports();
    }

    private void initializeViews() {
        menuButton = findViewById(R.id.menu_button);
        periodFilterSpinner = findViewById(R.id.period_filter_spinner);
        dateRangeText = findViewById(R.id.date_range_text);
        totalSalesText = findViewById(R.id.total_sales_text);
        totalOrdersText = findViewById(R.id.total_orders_text);
        avgOrderValueText = findViewById(R.id.avg_order_value_text);
        
        topProductsRecycler = findViewById(R.id.top_products_recycler);
        staffPerformanceRecycler = findViewById(R.id.staff_performance_recycler);
        ingredientUsageRecycler = findViewById(R.id.ingredient_usage_recycler);
        lowStockRecycler = findViewById(R.id.low_stock_recycler);

        menuButton.setOnClickListener(v -> {
            if (drawerLayout != null) {
                drawerLayout.openDrawer(findViewById(R.id.sidebar));
            }
        });
    }

    private void setupPeriodFilter() {
        // Setup spinner with periods
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, periods) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(Color.WHITE);
                textView.setTextSize(13);
                textView.setPadding(8, 8, 8, 8);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(Color.BLACK);
                textView.setTextSize(13);
                textView.setPadding(12, 12, 12, 12);
                textView.setBackgroundColor(Color.WHITE);
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        periodFilterSpinner.setAdapter(adapter);
        
        periodFilterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPeriodIndex = position;
                if (position == 3) { // Custom option
                    showCustomDatePicker();
                } else {
                    setDateRange(position);
                    loadAllReports();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    
    private void showCustomDatePicker() {
        // Create a custom dialog with start and end date pickers
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_custom_date_range, null);
        
        TextView startDateText = dialogView.findViewById(R.id.start_date_text);
        TextView endDateText = dialogView.findViewById(R.id.end_date_text);
        
        // Initialize with current dates or default to today
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = format.format(calendar.getTime());
        
        startDateText.setText(startDate != null ? startDate : today);
        endDateText.setText(endDate != null ? endDate : today);
        
        // Set click listeners for date pickers
        startDateText.setOnClickListener(v -> showDatePicker(true, startDateText));
        endDateText.setOnClickListener(v -> showDatePicker(false, endDateText));
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog);
        AlertDialog dialog = builder.setTitle("Custom Date Range")
                .setView(dialogView)
                .setPositiveButton("Apply", (dialogInterface, which) -> {
                    startDate = startDateText.getText().toString();
                    endDate = endDateText.getText().toString();
                    // Update date range display
                    dateRangeText.setText("Period: " + startDate + " to " + endDate);
                    loadAllReports();
                })
                .setNegativeButton("Cancel", (dialogInterface, which) -> {
                    // Reset to previous selection if cancelled
                    if (selectedPeriodIndex != 3) {
                        setDateRange(selectedPeriodIndex);
                    }
                })
                .create();
        
        // Set white background and fix button text colors
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.white);
        }
        
        dialog.show();
        
        // Force button text colors after showing
        android.widget.Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        android.widget.Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (positiveButton != null) {
            positiveButton.setTextColor(Color.parseColor("#8B5CF6"));
        }
        if (negativeButton != null) {
            negativeButton.setTextColor(Color.parseColor("#666666"));
        }
    }
    
    private void showDatePicker(boolean isStartDate, TextView targetTextView) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    String selectedDate = format.format(calendar.getTime());
                    targetTextView.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }
    

    private void setupRecyclerViews() {
        // Top Products
        topProductsAdapter = new TopProductsAdapter(this, topProductsList);
        topProductsRecycler.setLayoutManager(new LinearLayoutManager(this));
        topProductsRecycler.setAdapter(topProductsAdapter);
        
        // Staff Performance
        staffPerformanceAdapter = new StaffPerformanceAdapter(this, staffPerformanceList);
        staffPerformanceRecycler.setLayoutManager(new LinearLayoutManager(this));
        staffPerformanceRecycler.setAdapter(staffPerformanceAdapter);
        
        // Ingredient Usage
        ingredientUsageAdapter = new IngredientUsageAdapter(this, ingredientUsageList);
        ingredientUsageRecycler.setLayoutManager(new LinearLayoutManager(this));
        ingredientUsageRecycler.setAdapter(ingredientUsageAdapter);
        
        // Low Stock Alerts
        lowStockAdapter = new LowStockAdapter(this, lowStockAlertList);
        lowStockRecycler.setLayoutManager(new LinearLayoutManager(this));
        lowStockRecycler.setAdapter(lowStockAdapter);
    }

    private void setDateRange(int periodIndex) {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        endDate = format.format(calendar.getTime());
        
        switch (periodIndex) {
            case 0: // Today
                startDate = endDate;
                dateRangeText.setText("Period: Today");
                break;
            case 1: // This Week
                calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
                startDate = format.format(calendar.getTime());
                dateRangeText.setText("Period: This Week");
                break;
            case 2: // This Month
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                startDate = format.format(calendar.getTime());
                dateRangeText.setText("Period: This Month");
                break;
            case 3: // Last 30 Days
                calendar.add(Calendar.DAY_OF_MONTH, -30);
                startDate = format.format(calendar.getTime());
                // Reset calendar to today for end date
                calendar = Calendar.getInstance();
                endDate = format.format(calendar.getTime());
                dateRangeText.setText("Period: Last 30 Days");
                break;
            default:
                // For custom, keep current dates
                dateRangeText.setText("Period: " + startDate + " to " + endDate);
                break;
        }
    }

    private void loadAllReports() {
        new LoadAllReportsTask().execute();
    }

    // AsyncTask for loading all reports data
    private class LoadAllReportsTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                String period = getCurrentPeriod();
                String urlString = BASE_URL + "get_reports.php?period=" + period;
                
                // Always pass start_date and end_date for all periods
                urlString += "&start_date=" + startDate + "&end_date=" + endDate;
                
                Log.d(TAG, "Loading reports from: " + urlString);
                Log.d(TAG, "Date range: " + startDate + " to " + endDate);
                return makeHttpRequest(urlString);
            } catch (Exception e) {
                Log.e(TAG, "Reports request error: " + e.getMessage(), e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Log.d(TAG, "Reports response: " + result);
            
            if (result != null) {
                try {
                    JSONObject json = new JSONObject(result);
                    if (json.getBoolean("success")) {
                        JSONObject data = json.getJSONObject("data");
                        
                        // Update summary
                        totalSalesText.setText(String.format("Rp %,.0f", data.getDouble("total_sales")));
                        totalOrdersText.setText(String.valueOf(data.getInt("total_orders")));
                        avgOrderValueText.setText(String.format("Rp %,.0f", data.getDouble("avg_order_value")));
                        
                        // Update top products
                        topProductsList.clear();
                        org.json.JSONArray topProductsArray = data.getJSONArray("top_products");
                        for (int i = 0; i < topProductsArray.length(); i++) {
                            JSONObject product = topProductsArray.getJSONObject(i);
                            topProductsList.add(new TopProduct(
                                product.getString("name"),
                                product.getInt("total_sold")
                            ));
                        }
                        topProductsAdapter.notifyDataSetChanged();
                        
                        // Update staff performance
                        staffPerformanceList.clear();
                        org.json.JSONArray staffArray = data.getJSONArray("staff_performance");
                        for (int i = 0; i < staffArray.length(); i++) {
                            JSONObject staff = staffArray.getJSONObject(i);
                            staffPerformanceList.add(new StaffPerformance(
                                staff.getString("name"),
                                staff.getDouble("total_sales")
                            ));
                        }
                        staffPerformanceAdapter.notifyDataSetChanged();
                        
                        // Update ingredient usage
                        ingredientUsageList.clear();
                        org.json.JSONArray ingredientsArray = data.getJSONArray("ingredient_usage");
                        for (int i = 0; i < ingredientsArray.length(); i++) {
                            JSONObject ingredient = ingredientsArray.getJSONObject(i);
                            ingredientUsageList.add(new IngredientUsage(
                                ingredient.getString("name"),
                                ingredient.getDouble("quantity"),
                                ingredient.getString("unit")
                            ));
                        }
                        ingredientUsageAdapter.notifyDataSetChanged();
                        
                        // Update low stock alerts
                        lowStockAlertList.clear();
                        org.json.JSONArray lowStockArray = data.getJSONArray("low_stock_alerts");
                        if (lowStockArray.length() == 0) {
                            // Add a placeholder item when no alerts
                            lowStockAlertList.add(new LowStockAlert("No low stock items", 0, 0, ""));
                        } else {
                            for (int i = 0; i < lowStockArray.length(); i++) {
                                JSONObject alert = lowStockArray.getJSONObject(i);
                                lowStockAlertList.add(new LowStockAlert(
                                    alert.getString("name"),
                                    alert.getDouble("current_stock"),
                                    alert.getDouble("min_stock_level"),
                                    alert.getString("unit")
                                ));
                            }
                        }
                        lowStockAdapter.notifyDataSetChanged();
                        
                    } else {
                        String message = json.optString("message", "Failed to load reports");
                        Toast.makeText(ReportsActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Reports parse error: " + e.getMessage(), e);
                    Toast.makeText(ReportsActivity.this, "Error parsing reports data", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(ReportsActivity.this, "Failed to load reports", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private String getCurrentPeriod() {
        switch (selectedPeriodIndex) {
            case 0: return "today";
            case 1: return "this_week";
            case 2: return "this_month";
            case 3: return "custom"; // Custom date range
            default: return "today";
        }
    }


    private String makeHttpRequest(String urlString) throws Exception {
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
                    startActivity(new Intent(this, SalesActivity.class));
                    if (drawerLayout != null) drawerLayout.closeDrawers();
                });
            }

            if (reportsBtn != null) {
                reportsBtn.setOnClickListener(v -> {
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
