package com.famuute.dascafe.model;

import com.famuute.dascafe.model.OrderItem;

import java.util.List;

public class Order {
    private int id;
    private double total_amount;
    private String payment_method;
    private String order_date;
    private String status;
    private String staff_name;
    private List<OrderItem> items;

    // Constructors
    public Order() {}

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public double getTotalAmount() { return total_amount; }
    public void setTotalAmount(double total_amount) { this.total_amount = total_amount; }

    public String getPaymentMethod() { return payment_method; }
    public void setPaymentMethod(String payment_method) { this.payment_method = payment_method; }

    public String getOrderDate() { return order_date; }
    public void setOrderDate(String order_date) { this.order_date = order_date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStaffName() { return staff_name; }
    public void setStaffName(String staff_name) { this.staff_name = staff_name; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}