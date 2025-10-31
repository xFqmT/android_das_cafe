package com.famuute.dascafe.model;

public class StockAdjustment {
    private int id;
    private int ingredientId;
    private int userId;
    private String adjustmentType; // "in", "out", "correction"
    private double quantity;
    private String reason;
    private String createdAt;

    public StockAdjustment() {}

    public StockAdjustment(int id, int ingredientId, int userId, String adjustmentType, 
                          double quantity, String reason, String createdAt) {
        this.id = id;
        this.ingredientId = ingredientId;
        this.userId = userId;
        this.adjustmentType = adjustmentType;
        this.quantity = quantity;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    // Getters
    public int getId() { return id; }
    public int getIngredientId() { return ingredientId; }
    public int getUserId() { return userId; }
    public String getAdjustmentType() { return adjustmentType; }
    public double getQuantity() { return quantity; }
    public String getReason() { return reason; }
    public String getCreatedAt() { return createdAt; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setAdjustmentType(String adjustmentType) { this.adjustmentType = adjustmentType; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public void setReason(String reason) { this.reason = reason; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    // Helper methods
    public String getFormattedQuantity() {
        return String.format("%.1f", quantity);
    }

    public String getAdjustmentTypeDisplay() {
        switch (adjustmentType) {
            case "in": return "Stock In";
            case "out": return "Stock Out";
            case "correction": return "Correction";
            default: return adjustmentType;
        }
    }
}
