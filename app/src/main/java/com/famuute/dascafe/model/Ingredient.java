package com.famuute.dascafe.model;

public class Ingredient {
    private int id;
    private String name;
    private String unit;
    private double currentStock;
    private double minStockLevel;
    private double costPerUnit;

    public Ingredient() {}

    public Ingredient(int id, String name, String unit, double currentStock, double minStockLevel, double costPerUnit) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.currentStock = currentStock;
        this.minStockLevel = minStockLevel;
        this.costPerUnit = costPerUnit;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getUnit() { return unit; }
    public double getCurrentStock() { return currentStock; }
    public double getMinStockLevel() { return minStockLevel; }
    public double getCostPerUnit() { return costPerUnit; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setCurrentStock(double currentStock) { this.currentStock = currentStock; }
    public void setMinStockLevel(double minStockLevel) { this.minStockLevel = minStockLevel; }
    public void setCostPerUnit(double costPerUnit) { this.costPerUnit = costPerUnit; }

    // Helper methods
    public boolean isLowStock() {
        return currentStock <= minStockLevel;
    }

    public String getStockStatus() {
        return isLowStock() ? "Low Stock" : "In Stock";
    }

    public String getFormattedCurrentStock() {
        return String.format("%.1f %s", currentStock, unit);
    }

    public String getFormattedMinStock() {
        return String.format("%.1f %s", minStockLevel, unit);
    }

    public String getFormattedCost() {
        return String.format("Rp %,.0f", costPerUnit);
    }
}
