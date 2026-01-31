package com.technos.salesperson.Adapter;

public class SalesReturn_fetch {
    private String idCust;
    private String nameCust;

    public SalesReturn_fetch(String idCust, String nameCust) {
        this.idCust = idCust;
        this.nameCust = nameCust;
    }

    public String getIdCust() {
        return idCust;
    }

    public void setIdCust(String idCust) {
        this.idCust = idCust;
    }

    public String getNameCust() {
        return nameCust;
    }

    public void setNameCust(String nameCust) {
        this.nameCust = nameCust;
    }
}
