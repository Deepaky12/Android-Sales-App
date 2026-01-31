package com.technos.salesperson.Adapter;

public class Item {
    private String itemNo;
    private String itemName;

    public Item(String itemNo, String itemName) {
        this.itemNo = itemNo;
        this.itemName = itemName;
    }

    public String getItemNo() {
        return itemNo;
    }

    public String getItemName() {
        return itemName;
    }

    @Override
    public String toString() {
        return itemNo + " - " + itemName;  // Display both ITEMNO and ITEM_NAME in the suggestion list
    }
}
