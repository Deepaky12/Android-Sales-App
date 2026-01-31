package com.technos.salesperson.Adapter;

public class Company {
    private String ORGID;
    private String CONAME;
    private String EMAILHOST;
    private String EMAILUSER;
    private String EMAILPSWD;
    private int EMAILPORT;
    private String EMAILADDR; // Added
    private String CCADDR;    // Added
    private String BCCADDR;   // Added

    // Constructor
    public Company(String ORGID, String CONAME, String EMAILHOST, String EMAILUSER, String EMAILPSWD, int EMAILPORT, String EMAILADDR, String CCADDR, String BCCADDR) {
        this.ORGID = ORGID;
        this.CONAME = CONAME;
        this.EMAILHOST = EMAILHOST;
        this.EMAILUSER = EMAILUSER;
        this.EMAILPSWD = EMAILPSWD;
        this.EMAILPORT = EMAILPORT;
        this.EMAILADDR = EMAILADDR; // Added
        this.CCADDR = CCADDR;       // Added
        this.BCCADDR = BCCADDR;     // Added
    }

    // Getters
    public String getORGID() {
        return ORGID;
    }

    public String getCONAME() {
        return CONAME;
    }

    public String getEMAILHOST() {
        return EMAILHOST;
    }

    public String getEMAILUSER() {
        return EMAILUSER;
    }

    public String getEMAILPSWD() {
        return EMAILPSWD;
    }

    public int getEMAILPORT() {
        return EMAILPORT;
    }

    public String getEMAILADDR() { // Added
        return EMAILADDR;
    }

    public String getCCADDR() {    // Added
        return CCADDR;
    }

    public String getBCCADDR() {   // Getter for BCCADDR
        return BCCADDR;
    }

    // Setters
    public void setORGID(String ORGID) {
        this.ORGID = ORGID;
    }

    public void setCONAME(String CONAME) {
        this.CONAME = CONAME;
    }

    public void setEMAILHOST(String EMAILHOST) {
        this.EMAILHOST = EMAILHOST;
    }

    public void setEMAILUSER(String EMAILUSER) {
        this.EMAILUSER = EMAILUSER;
    }

    public void setEMAILPSWD(String EMAILPSWD) {
        this.EMAILPSWD = EMAILPSWD;
    }

    public void setEMAILPORT(int EMAILPORT) {
        this.EMAILPORT = EMAILPORT;
    }

    public void setEMAILADDR(String EMAILADDR) { // Added
        this.EMAILADDR = EMAILADDR;
    }

    public void setCCADDR(String CCADDR) {       // Added
        this.CCADDR = CCADDR;
    }

    public void setBCCADDR(String BCCADDR) {     // Setter for BCCADDR
        this.BCCADDR = BCCADDR;
    }
}
