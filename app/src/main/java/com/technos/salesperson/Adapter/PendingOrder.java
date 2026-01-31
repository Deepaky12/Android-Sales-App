package com.technos.salesperson.Adapter;

public class PendingOrder {

    private String ordno;
    private String custid;

    // Constructor
    public PendingOrder(String ordno, String custid) {
        this.ordno = ordno;
        this.custid = custid;
    }

    // Getter for custid
    public String getCustid() {
        return custid;
    }

    // Setter for custid
    public void setCustid(String custid) {
        this.custid = custid;
    }

    // Getter for ordno
    public String getOrdno() {
        return ordno;
    }

    // Setter for ordno
    public void setOrdno(String ordno) {
        this.ordno = ordno;
    }

    // Override toString() to display custid and ordno together
    @Override
    public String toString() {
        return custid + " - " + ordno; // Display both custid and ordno in the AutoCompleteTextView
    }
}
