package com.technos.salesperson.Adapter;

public class Agent {

    private String codeSlsp;
    private String nameEmpl;

    // Constructor
    public Agent(String codeSlsp, String nameEmpl) {
        this.codeSlsp = codeSlsp.trim();  // Trim the values to remove extra spaces
        this.nameEmpl = nameEmpl.trim();  // Trim the values to remove extra spaces
    }

    // Getters
    public String getCodeSlsp() {
        return codeSlsp;
    }

    public String getNameEmpl() {
        return nameEmpl;
    }

    // Override toString to display both CODE and NAME in AutoCompleteTextView
    @Override
    public String toString() {
        return nameEmpl + " (" + codeSlsp + ")";  // Display name and code in the AutoCompleteTextView
    }
}
