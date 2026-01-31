package com.technos.salesperson.Adapter;

public class Machine {
    private String machineID;
    private String machineUID;
    private String machineDesc;
    private String opname;

    public Machine(String machineID, String machineUID, String machineDesc,String opname) {
        this.machineID = machineID;
        this.machineUID = machineUID;
        this.machineDesc = machineDesc;
        this.opname = opname;
    }

    public String getMachineID() {
        return machineID;
    }

    public String getMachineUID() {
        return machineUID;
    }

    public String getMachineDesc() {
        return machineDesc;
    }
    public String getopname() {
        return opname;
    }
}
