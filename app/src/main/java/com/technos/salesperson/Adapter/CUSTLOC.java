package com.technos.salesperson.Adapter;

public class CUSTLOC {
    private String idCust;
    private String nameCust;
    private String location;  // Location field

    // Constructor with the location parameter
    public CUSTLOC(String idCust, String nameCust, String location) {
        this.idCust = idCust;
        this.nameCust = nameCust;
        this.location = location;  // Set location correctly in the constructor
    }

    // Getter for idCust
    public String getIdCust() {
        return idCust;
    }

    // Getter for nameCust
    public String getNameCust() {
        return nameCust;
    }

    // Getter for location
    public String getLocation() {
        return location;
    }

    // Override toString to include idCust, nameCust, and location
    @Override
    public String toString() {
        return idCust + " - " + nameCust + " - " + location;  // Customize how you want to display it
    }
}
