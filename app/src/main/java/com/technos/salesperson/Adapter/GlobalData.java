package com.technos.salesperson.Adapter;

public class GlobalData {

    private static GlobalData instance;   // Singleton instance

    private String selectedOrgId = "";    // Variable to store the selected ORGID
    private String emailHost = "";        // Variable to store the email host
    private String emailUser = "";        // Variable to store the email user
    private String emailPswd = "";        // Variable to store the email password
    private int emailPort = -1;           // Variable to store the email port, initialized to -1 to indicate it is not set
    private String emailAddr = "";        // Variable to store the email address (new field)
    private String ccAddr = "";           // Variable to store the CC address (new field)
    private String bccAddr = "";          // Variable to store the BCC address (new field)
    private String selectedCompanyName = ""; // New field to store the selected company name

    // Private constructor to prevent instantiation
    private GlobalData() {}

    // Method to get the Singleton instance of GlobalData
    public static GlobalData getInstance() {
        if (instance == null) {
            instance = new GlobalData();
        }
        return instance;
    }

    // Getter and Setter for selectedOrgId
    public String getSelectedOrgId() {
        return selectedOrgId;
    }

    public void setSelectedOrgId(String selectedOrgId) {
        this.selectedOrgId = selectedOrgId;
    }

    // Getter and Setter for emailHost
    public String getEmailHost() {
        return emailHost;
    }

    public void setEmailHost(String emailHost) {
        this.emailHost = emailHost;
    }

    // Getter and Setter for emailUser
    public String getEmailUser() {
        return emailUser;
    }

    public void setEmailUser(String emailUser) {
        this.emailUser = emailUser;
    }

    // Getter and Setter for emailPswd
    public String getEmailPswd() {
        return emailPswd;
    }

    public void setEmailPswd(String emailPswd) {
        this.emailPswd = emailPswd;
    }

    // Getter and Setter for emailPort
    public int getEmailPort() {
        return emailPort;
    }

    public void setEmailPort(int emailPort) {
        this.emailPort = emailPort;
    }

    // Getter and Setter for emailAddr (new)
    public String getEmailAddr() {
        return emailAddr;
    }

    public void setEmailAddr(String emailAddr) {
        this.emailAddr = emailAddr;
    }

    // Getter and Setter for ccAddr (new)
    public String getCcAddr() {
        return ccAddr;
    }

    public void setCcAddr(String ccAddr) {
        this.ccAddr = ccAddr;
    }

    // Getter and Setter for bccAddr (new)
    public String getBccAddr() {
        return bccAddr;
    }

    public void setBccAddr(String bccAddr) {
        this.bccAddr = bccAddr;
    }

    // Getter and Setter for selectedCompanyName (new)
    public String getSelectedCompanyName() {
        return selectedCompanyName;
    }

    public void setSelectedCompanyName(String selectedCompanyName) {
        this.selectedCompanyName = selectedCompanyName;
    }
}
