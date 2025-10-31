package com.famuute.dascafe.model;

public class Pagination {
    private int current_page;
    private int total_pages;
    private int total_orders;
    private boolean has_next;
    private boolean has_prev;
    private int limit;

    // Constructors
    public Pagination() {}

    // Getters and setters
    public int getCurrentPage() { return current_page; }
    public void setCurrentPage(int current_page) { this.current_page = current_page; }

    public int getTotalPages() { return total_pages; }
    public void setTotalPages(int total_pages) { this.total_pages = total_pages; }

    public int getTotalOrders() { return total_orders; }
    public void setTotalOrders(int total_orders) { this.total_orders = total_orders; }

    public boolean isHasNext() { return has_next; }
    public void setHasNext(boolean has_next) { this.has_next = has_next; }

    public boolean isHasPrev() { return has_prev; }
    public void setHasPrev(boolean has_prev) { this.has_prev = has_prev; }

    public int getLimit() { return limit; }
    public void setLimit(int limit) { this.limit = limit; }
}