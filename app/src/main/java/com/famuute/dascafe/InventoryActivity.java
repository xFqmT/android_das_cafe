package com.famuute.dascafe;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.famuute.dascafe.adapter.InventoryAdapter;
import com.famuute.dascafe.model.Ingredient;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class InventoryActivity extends AppCompatActivity implements InventoryAdapter.OnInventoryItemClickListener {

    private RecyclerView ingredientsRecycler;
    private EditText searchIngredients;
    private Button addIngredientButton;
    private ImageButton menuButton;
    private DrawerLayout drawerLayout;
    private InventoryAdapter adapter;
    private List<Ingredient> ingredientList = new ArrayList<>();
    private List<Ingredient> filteredList = new ArrayList<>();

    private static final String BASE_URL = "https://multicolored-nulliparous-sook.ngrok-free.dev/android-api/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        // Setup sidebar navigation
        drawerLayout = findViewById(R.id.drawer_layout);
        setupSidebarButtons();

        initViews();
        setupRecyclerView();
        setupListeners();
        loadIngredients();
    }

    private void initViews() {
        ingredientsRecycler = findViewById(R.id.ingredients_recycler);
        searchIngredients = findViewById(R.id.search_ingredients);
        addIngredientButton = findViewById(R.id.add_ingredient_button);
        menuButton = findViewById(R.id.menu_button);

        menuButton.setOnClickListener(v -> {
            if (drawerLayout != null) {
                drawerLayout.openDrawer(findViewById(R.id.sidebar));
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new InventoryAdapter(this, filteredList, this);
        ingredientsRecycler.setLayoutManager(new LinearLayoutManager(this));
        ingredientsRecycler.setAdapter(adapter);
    }

    private void setupListeners() {
        addIngredientButton.setOnClickListener(v -> showAddIngredientDialog());

        searchIngredients.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterIngredients(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void filterIngredients(String query) {
        filteredList.clear();
        if (TextUtils.isEmpty(query)) {
            filteredList.addAll(ingredientList);
        } else {
            for (Ingredient ingredient : ingredientList) {
                if (ingredient.getName().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(ingredient);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void loadIngredients() {
        new LoadIngredientsTask().execute();
    }

    private void showAddIngredientDialog() {
        showIngredientDialog(null, false);
    }

    private void showEditIngredientDialog(Ingredient ingredient) {
        showIngredientDialog(ingredient, true);
    }

    private void showIngredientDialog(Ingredient ingredient, boolean isEdit) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_ingredient, null);
        
        TextView titleText = dialogView.findViewById(R.id.dialog_title);
        EditText nameInput = dialogView.findViewById(R.id.ingredient_name_input);
        EditText unitInput = dialogView.findViewById(R.id.ingredient_unit_input);
        EditText currentStockInput = dialogView.findViewById(R.id.current_stock_input);
        EditText minStockInput = dialogView.findViewById(R.id.min_stock_input);
        EditText costInput = dialogView.findViewById(R.id.cost_per_unit_input);
        Button cancelButton = dialogView.findViewById(R.id.cancel_button);
        Button saveButton = dialogView.findViewById(R.id.save_button);

        if (isEdit && ingredient != null) {
            titleText.setText("Edit Ingredient: " + ingredient.getName());
            nameInput.setText(ingredient.getName());
            unitInput.setText(ingredient.getUnit());
            currentStockInput.setText(String.valueOf(ingredient.getCurrentStock()));
            minStockInput.setText(String.valueOf(ingredient.getMinStockLevel()));
            costInput.setText(String.valueOf(ingredient.getCostPerUnit()));
            saveButton.setText("Update Ingredient");
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        saveButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String unit = unitInput.getText().toString().trim();
            String currentStockStr = currentStockInput.getText().toString().trim();
            String minStockStr = minStockInput.getText().toString().trim();
            String costStr = costInput.getText().toString().trim();

            if (validateIngredientForm(name, unit, currentStockStr, minStockStr, costStr)) {
                double currentStock = Double.parseDouble(currentStockStr);
                double minStock = Double.parseDouble(minStockStr);
                double cost = Double.parseDouble(costStr);

                if (isEdit && ingredient != null) {
                    updateIngredient(ingredient.getId(), name, unit, minStock, cost);
                } else {
                    createIngredient(name, unit, currentStock, minStock, cost);
                }
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private boolean validateIngredientForm(String name, String unit, String currentStock, String minStock, String cost) {
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(unit)) {
            Toast.makeText(this, "Unit is required", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            double stock = Double.parseDouble(currentStock);
            double min = Double.parseDouble(minStock);
            double costValue = Double.parseDouble(cost);
            if (stock < 0 || min < 0 || costValue < 0) {
                Toast.makeText(this, "Values must be positive", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void showAdjustStockDialog(Ingredient ingredient) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_adjust_stock, null);
        
        TextView titleText = dialogView.findViewById(R.id.dialog_title);
        TextView ingredientNameDisplay = dialogView.findViewById(R.id.ingredient_name_display);
        Spinner adjustmentTypeSpinner = dialogView.findViewById(R.id.adjustment_type_spinner);
        EditText quantityInput = dialogView.findViewById(R.id.quantity_input);
        EditText reasonInput = dialogView.findViewById(R.id.reason_input);
        Button cancelButton = dialogView.findViewById(R.id.cancel_button);
        Button saveButton = dialogView.findViewById(R.id.save_adjustment_button);

        titleText.setText("Adjust Stock: " + ingredient.getName());
        ingredientNameDisplay.setText(ingredient.getName());

        // Setup spinner
        String[] adjustmentTypes = {"Add Stock", "Use/Remove Stock", "Correct Stock"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, adjustmentTypes);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        adjustmentTypeSpinner.setAdapter(spinnerAdapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        saveButton.setOnClickListener(v -> {
            String quantityStr = quantityInput.getText().toString().trim();
            String reason = reasonInput.getText().toString().trim();
            int adjustmentTypeIndex = adjustmentTypeSpinner.getSelectedItemPosition();

            if (validateAdjustmentForm(quantityStr, adjustmentTypeIndex, ingredient)) {
                double quantity = Double.parseDouble(quantityStr);
                String adjustmentType = getAdjustmentTypeValue(adjustmentTypeIndex);
                adjustStock(ingredient.getId(), adjustmentType, quantity, reason);
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private boolean validateAdjustmentForm(String quantityStr, int adjustmentTypeIndex, Ingredient ingredient) {
        if (TextUtils.isEmpty(quantityStr)) {
            Toast.makeText(this, "Quantity is required", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            double quantity = Double.parseDouble(quantityStr);
            if (quantity <= 0) {
                Toast.makeText(this, "Quantity must be positive", Toast.LENGTH_SHORT).show();
                return false;
            }
            // Check if removing more than available stock
            if (adjustmentTypeIndex == 1 && quantity > ingredient.getCurrentStock()) {
                Toast.makeText(this, "Cannot remove more than available stock", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private String getAdjustmentTypeValue(int index) {
        switch (index) {
            case 0: return "in";
            case 1: return "out";
            case 2: return "correction";
            default: return "in";
        }
    }

    @Override
    public void onEditClick(Ingredient ingredient) {
        showEditIngredientDialog(ingredient);
    }

    @Override
    public void onAdjustStockClick(Ingredient ingredient) {
        showAdjustStockDialog(ingredient);
    }

    // API Tasks
    private class LoadIngredientsTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL(BASE_URL + "get_ingredients.php");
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
                Toast.makeText(InventoryActivity.this, "Failed to load ingredients", Toast.LENGTH_LONG).show();
                return;
            }
            try {
                JSONArray ingredients = new JSONArray(result);
                ingredientList.clear();
                for (int i = 0; i < ingredients.length(); i++) {
                    JSONObject obj = ingredients.getJSONObject(i);
                    int id = obj.getInt("id");
                    String name = obj.getString("name");
                    String unit = obj.getString("unit");
                    double currentStock = obj.getDouble("current_stock");
                    double minStockLevel = obj.getDouble("min_stock_level");
                    double costPerUnit = obj.getDouble("cost_per_unit");
                    
                    Ingredient ingredient = new Ingredient(id, name, unit, currentStock, minStockLevel, costPerUnit);
                    ingredientList.add(ingredient);
                }
                filterIngredients("");
            } catch (Exception e) {
                Toast.makeText(InventoryActivity.this, "Parse error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void createIngredient(String name, String unit, double currentStock, double minStock, double cost) {
        new CreateIngredientTask().execute(name, unit, String.valueOf(currentStock), String.valueOf(minStock), String.valueOf(cost));
    }

    private void updateIngredient(int id, String name, String unit, double minStock, double cost) {
        new UpdateIngredientTask().execute(String.valueOf(id), name, unit, String.valueOf(minStock), String.valueOf(cost));
    }

    private void adjustStock(int ingredientId, String adjustmentType, double quantity, String reason) {
        new AdjustStockTask().execute(String.valueOf(ingredientId), adjustmentType, String.valueOf(quantity), reason);
    }

    private class CreateIngredientTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                JSONObject json = new JSONObject();
                json.put("name", params[0]);
                json.put("unit", params[1]);
                json.put("current_stock", params[2]);
                json.put("min_stock_level", params[3]);
                json.put("cost_per_unit", params[4]);

                return sendPostRequest("create_ingredient.php", json.toString());
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null && result.contains("success")) {
                Toast.makeText(InventoryActivity.this, "Ingredient created successfully", Toast.LENGTH_SHORT).show();
                loadIngredients();
            } else {
                Toast.makeText(InventoryActivity.this, "Failed to create ingredient", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private class UpdateIngredientTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                JSONObject json = new JSONObject();
                json.put("id", params[0]);
                json.put("name", params[1]);
                json.put("unit", params[2]);
                json.put("min_stock_level", params[3]);
                json.put("cost_per_unit", params[4]);

                return sendPostRequest("update_ingredient.php", json.toString());
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null && result.contains("success")) {
                Toast.makeText(InventoryActivity.this, "Ingredient updated successfully", Toast.LENGTH_SHORT).show();
                loadIngredients();
            } else {
                Toast.makeText(InventoryActivity.this, "Failed to update ingredient", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private class AdjustStockTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                JSONObject json = new JSONObject();
                json.put("ingredient_id", params[0]);
                json.put("adjustment_type", params[1]);
                json.put("quantity", params[2]);
                json.put("reason", params[3]);
                json.put("user_id", 1); // Default user ID

                return sendPostRequest("adjust_stock.php", json.toString());
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null && result.contains("success")) {
                Toast.makeText(InventoryActivity.this, "Stock adjusted successfully", Toast.LENGTH_SHORT).show();
                loadIngredients();
            } else {
                Toast.makeText(InventoryActivity.this, "Failed to adjust stock", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String sendPostRequest(String endpoint, String jsonData) {
        try {
            URL url = new URL(BASE_URL + endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            byte[] input = jsonData.getBytes("UTF-8");
            try (OutputStream os = conn.getOutputStream()) {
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
                    startActivity(new Intent(this, ReportsActivity.class));
                    if (drawerLayout != null) drawerLayout.closeDrawers();
                });
            }

            if (inventoryBtn != null) {
                inventoryBtn.setOnClickListener(v -> {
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
