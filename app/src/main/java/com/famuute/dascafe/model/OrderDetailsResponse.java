// OrderDetailsResponse.java
package com.famuute.dascafe.model;

import com.famuute.dascafe.model.Order;

public class OrderDetailsResponse {
    private boolean success;
    private String message;
    private com.famuute.dascafe.model.Order order;

    // Constructors
    public OrderDetailsResponse() {}

    // Getters and setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public com.famuute.dascafe.model.Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
}