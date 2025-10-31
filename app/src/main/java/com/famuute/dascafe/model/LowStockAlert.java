package com.famuute.dascafe.model;

public class LowStockAlert {
    private String name;
    private double currentStock;
    private double minStockLevel;
    private String unit;

    public LowStockAlert() {}

    public LowStockAlert(String name, double currentStock, double minStockLevel, String unit) {
        this.name = name;
        this.currentStock = currentStock;
        this.minStockLevel = minStockLevel;
        this.unit = unit;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(double currentStock) {
        this.currentStock = currentStock;
    }

    public double getMinStockLevel() {
        return minStockLevel;
    }

    public void setMinStockLevel(double minStockLevel) {
        this.minStockLevel = minStockLevel;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
