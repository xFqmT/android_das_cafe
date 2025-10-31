package com.famuute.dascafe.model;

public class OrderItem {
    private int product_id;
    private String product_name;
    private int quantity;
    private double price;
    private double subtotal;

    // Constructors
    public OrderItem() {}

    // Getters and setters
    public int getProductId() { return product_id; }
    public void setProductId(int product_id) { this.product_id = product_id; }

    public String getProductName() { return product_name; }
    public void setProductName(String product_name) { this.product_name = product_name; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}