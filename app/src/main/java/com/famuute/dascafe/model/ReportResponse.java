package com.famuute.dascafe.model;

import java.util.List;

public class ReportResponse<T> {
    private boolean success;
    private String message;
    private List<T> data;

    public ReportResponse() {}

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }
}
