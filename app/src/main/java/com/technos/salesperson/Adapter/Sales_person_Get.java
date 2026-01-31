package com.technos.salesperson.Adapter;

public class Sales_person_Get {

    private String SPRCUID;  // Use String since SPRCUID is a CHAR
    private String NAME;

    // Constructor
    public Sales_person_Get(String SPRCUID, String NAME) {
        this.SPRCUID = SPRCUID;
        this.NAME = NAME;
    }

    public String getSPRCUID() {
        return SPRCUID;
    }

    public void setSPRCUID(String SPRCUID) {
        this.SPRCUID = SPRCUID;
    }

    public String getNAME() {
        return NAME;
    }

    public void setNAME(String NAME) {
        this.NAME = NAME;
    }
}
