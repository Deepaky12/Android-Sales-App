package com.technos.salesperson.Adapter;

public class INVSales {
    private String idInvC;

    private String invDate;

    public INVSales(String idInvC, String invDate) {
        this.idInvC = idInvC;
        this.invDate = invDate;
    }

    public String getIdInvC() {
        return idInvC;
    }

    public void setIdInvC(String idInvC) {
        this.idInvC = idInvC;
    }

    public String getInvDate() {
        return invDate;
    }

    public void setInvDate(String invDate) {
        this.invDate = invDate;
    }
}
