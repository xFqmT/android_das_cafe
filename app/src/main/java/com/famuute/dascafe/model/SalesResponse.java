package com.famuute.dascafe.model;

import com.famuute.dascafe.model.Order;
import com.famuute.dascafe.model.Pagination;

import java.util.List;

public class SalesResponse {
    private boolean success;
    private List<Order> data;
    private Pagination pagination;
    private double total_sales;

    // Constructors
    public SalesResponse() {}

    // Getters and setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public List<Order> getData() { return data; }
    public void setData(List<Order> data) { this.data = data; }

    public Pagination getPagination() { return pagination; }
    public void setPagination(Pagination pagination) { this.pagination = pagination; }

    public double getTotalSales() { return total_sales; }
    public void setTotalSales(double total_sales) { this.total_sales = total_sales; }
}
