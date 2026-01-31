package com.technos.salesperson.Adapter;

public class OrderCustomer {
    private String ordno;
    private String custid;

    // Constructor
    public OrderCustomer(String ordno, String custid) {
        this.ordno = ordno;
        this.custid = custid;
    }

    // Getters
    public String getOrdno() {
        return ordno;
    }

    public String getCustid() {
        return custid;
    }

    // Override toString() to return the ordno for AutoCompleteTextView display
    @Override
    public String toString() {
        return ordno;  // This will display the ordno in the dropdown
    }
}
