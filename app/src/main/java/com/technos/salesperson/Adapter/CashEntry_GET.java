package com.technos.salesperson.Adapter;

public class CashEntry_GET {
    private String idCust;
    private String nameCust;

    public CashEntry_GET(String idCust, String nameCust) {
        this.idCust = idCust;
        this.nameCust = nameCust;
    }

    public String getIdCust() {
        return idCust;
    }

    public String getNameCust() {
        return nameCust;
    }

    @Override
    public String toString() {
        return idCust + " - " + nameCust; // Display both ID and Name
    }
}
