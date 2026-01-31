package com.technos.salesperson.Adapter;

public class CustomerGroup {

    private String idgrp;
    private String grpnm;

    // Constructor
    public CustomerGroup(String idgrp, String grpnm) {
        this.idgrp = idgrp;
        this.grpnm = grpnm;
    }

    // Getters
    public String getIdgrp() {
        return idgrp;
    }

    public String getGrpnm() {
        return grpnm;
    }

    // Optional: You can override toString() if you want to display `grpnm` in AutoCompleteTextView
    @Override
    public String toString() {
        return idgrp;  // Showing the group name in the AutoCompleteTextView
    }
}
