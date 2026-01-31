package com.technos.salesperson.Adapter;

public class ItemonInv {
    private String item;
    private String desc;

    // Constructor
    public ItemonInv(String item, String desc) {
        this.item = item;
        this.desc = desc;
    }

    public ItemonInv() {

    }

    // Getters and Setters
    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    // Optional: Override toString() for easy display
    @Override
    public String toString() {
        return "ItemonInv{" +
                "item='" + item + '\'' +
                ", desc='" + desc + '\'' +
                '}';
    }
}
