package com.technos.salesperson.Adapter;

public class ItemStock {
    private String itemNo;
    private String description;
    private String location;
    private double stockInHand;
    private double stockAval;
    private double qtyCommit;

    // Constructor
    public ItemStock(String itemNo, String description, String location, double stockInHand, double stockAval, double qtyCommit) {
        this.itemNo = itemNo;
        this.description = description;
        this.location = location;
        this.stockInHand = stockInHand;
        this.stockAval = stockAval;
        this.qtyCommit = qtyCommit;
    }

    // Getters
    public String getItemNo() { return itemNo; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public double getStockInHand() { return stockInHand; }
    public double getStockAval() { return stockAval; }
    public double getQtyCommit() { return qtyCommit; }
}

