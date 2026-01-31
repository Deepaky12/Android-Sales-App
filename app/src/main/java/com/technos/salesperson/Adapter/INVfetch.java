package com.technos.salesperson.Adapter;

import java.io.Serializable;
import java.math.BigDecimal;

public class INVfetch implements Serializable {
    private String idCust;       // Customer ID (char)
    private String idInvC;       // Invoice ID (char)
    private BigDecimal invDecDt; // Invoice Date (decimal)
    private String dueDate;      // Due Date (varchar)
    private BigDecimal outSamt;  // Outstanding Amount (numeric)
    private String invDate;      // Invoice Date (string)
    private BigDecimal invNetWtx; // Invoice Net Weight (decimal)
    private BigDecimal amountPay; // Added field for manual payment amount

    // Constructor now accepts invDate as a String
    public INVfetch(String idCust, String idInvC, BigDecimal invDecDt, String dueDate, BigDecimal outSamt,
                    String invDate, BigDecimal invNetWtx, BigDecimal amountPay) {
        this.idCust = idCust;
        this.idInvC = idInvC;
        this.invDecDt = invDecDt;
        this.dueDate = dueDate;
        this.outSamt = outSamt;
        this.invDate = invDate;  // Directly assign String to invDate
        this.invNetWtx = invNetWtx;
        this.amountPay = amountPay; // Initialize the amountPay field
    }

    // Getter and Setter for invDate (String)
    public String getInvDate() {
        return invDate;
    }

    public void setInvDate(String invDate) {
        this.invDate = invDate;
    }

    // Getters and Setters for other fields
    public String getIdCust() {
        return idCust;
    }

    public void setIdCust(String idCust) {
        this.idCust = idCust;
    }

    public String getIdInvC() {
        return idInvC;
    }

    public void setIdInvC(String idInvC) {
        this.idInvC = idInvC;
    }

    public BigDecimal getInvDecDt() {
        return invDecDt;
    }

    public void setInvDecDt(BigDecimal invDecDt) {
        this.invDecDt = invDecDt;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public BigDecimal getOutSamt() {
        return outSamt;
    }

    public void setOutSamt(BigDecimal outSamt) {
        this.outSamt = outSamt;
    }

    public BigDecimal getInvNetWtx() {
        return invNetWtx;
    }

    public void setInvNetWtx(BigDecimal invNetWtx) {
        this.invNetWtx = invNetWtx;
    }

    // Getter and Setter for the amountPay field
    public BigDecimal getAmountPay() {
        return amountPay;
    }

    public void setAmountPay(BigDecimal amountPay) {
        this.amountPay = amountPay;
    }

    @Override
    public String toString() {
        return idInvC; // Display only the Invoice ID in dropdowns
    }
}
