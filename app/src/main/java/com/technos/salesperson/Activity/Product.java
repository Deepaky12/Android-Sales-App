package com.technos.salesperson.Activity;

public class Product {
    private String itemNo;
    private String itemName;

    // Default constructor
    public Product() {}

    // Constructor with parameters (optional)
    public Product(String itemNo, String itemName) {
        this.itemNo = itemNo;
        this.itemName = itemName;
    }

    // Getters and Setters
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

    @Override
    public String toString() {
        return "ProductData{" +
                "itemNo='" + itemNo + '\'' +
                ", itemName='" + itemName + '\'' +
                '}';
    }
}
