package com.technos.salesperson.Adapter;

public class ProductData {
    private String uom;
    private String itemNo;
    private String itemName;
    private String category;
    private String date; // Add date field

    // Constructor to initialize all fields
    public ProductData(String uom, String itemNo, String itemName, String category, String date) {
        this.uom = uom;
        this.itemNo = itemNo;
        this.itemName = itemName;
        this.category = category;
        this.date = date; // Initialize date
    }

    // Getter and Setter methods

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public String getItemNo() {
        return itemNo;
    }

    public void setItemNo(String itemNo) {
        this.itemNo = itemNo;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    // Getter and Setter for date
    public String getDate() {
        return date; // Getter for date
    }

    public void setDate(String date) {
        this.date = date; // Setter for date
    }
}
