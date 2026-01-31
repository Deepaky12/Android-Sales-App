package com.technos.salesperson.Adapter;

import java.math.BigDecimal;

public class Invoice_get {
    private BigDecimal shiUniq;  // Unique identifier for the invoice
    private String shiNumber;     // Invoice number
    private BigDecimal shiDate;   // Invoice date (if needed)

    // Constructor
    public Invoice_get(BigDecimal shiUniq, String shiNumber, BigDecimal shiDate) {
        this.shiUniq = shiUniq;
        this.shiNumber = shiNumber;
        this.shiDate = shiDate;
    }

    // Getters and Setters
    public BigDecimal getShiUniq() {
        return shiUniq;
    }

    public void setShiUniq(BigDecimal shiUniq) {
        this.shiUniq = shiUniq;
    }

    public String getShiNumber() {
        return shiNumber;
    }

    public void setShiNumber(String shiNumber) {
        this.shiNumber = shiNumber;
    }

    public BigDecimal getShiDate() {
        return shiDate;
    }

    public void setShiDate(BigDecimal shiDate) {
        this.shiDate = shiDate;
    }
}
