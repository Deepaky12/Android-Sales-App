package com.technos.salesperson.Adapter;

public class customer_loc {

    private String location;  // Location field
    private String description; // Description field

    // Constructor with location and description parameters
    public customer_loc(String location, String description) {
        this.location = location;  // Set location correctly
        this.description = description;  // Set description correctly
    }

    // Getter for location
    public String getLocation() {
        return location;
    }

    // Getter for description
    public String getDescription() {
        return description;
    }

    // Override toString to return the location and description in a displayable format
    @Override
    public String toString() {
        return location + " - " + description;  // Format for display (e.g., "ED - EXPORT DISTRIBUTION")
    }
}
