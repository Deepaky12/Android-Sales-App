package com.technos.salesperson.Adapter;

public class Customer {
    private String id;
    private String name;

    public Customer(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        // This will be shown in the suggestion list: IDCUST - NAMECUST
        return id + " - " + name;
    }
}

