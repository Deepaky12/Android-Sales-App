package com.technos.salesperson.OnilneQCAdapter;

import android.os.Parcel;
import android.os.Parcelable;

import java.math.BigDecimal;

public class Screw_Class implements Parcelable {

    private int srNo; // SrNo
    private String grade; // Grade
    private String size; // Size
    private String heatNo; // Heat No
    private int noOfCoils; // No of Coils
    private String qty; // Quantity

    // Updated constructor
    public Screw_Class(int srNo, String grade, String size, String heatNo, int noOfCoils, String qty) {
        this.srNo = srNo;
        this.grade = grade != null ? grade : "Unknown Grade";
        this.size = size != null ? size : "Unknown Size";
        this.heatNo = heatNo != null ? heatNo : "Unknown Heat No";
        this.noOfCoils = noOfCoils;
        this.qty = qty != null ? qty : "0"; // Default quantity to "0" if null
    }

    // Getter and setter methods
    public int getSrNo() {
        return srNo;
    }

    public void setSrNo(int srNo) {
        this.srNo = srNo;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade != null ? grade : "Unknown Grade";
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size != null ? size : "Unknown Size";
    }

    public String getHeatNo() {
        return heatNo;
    }

    public void setHeatNo(String heatNo) {
        this.heatNo = heatNo != null ? heatNo : "Unknown Heat No";
    }

    public int getNoOfCoils() {
        return noOfCoils;
    }

    public void setNoOfCoils(int noOfCoils) {
        this.noOfCoils = noOfCoils;
    }

    public String getQty() {
        return qty;
    }

    public void setQty(String qty) {
        this.qty = qty != null ? qty : "0";
    }

    // Parcelable implementation
    protected Screw_Class(Parcel in) {
        srNo = in.readInt();
        grade = in.readString();
        size = in.readString();
        heatNo = in.readString();
        noOfCoils = in.readInt();
        qty = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(srNo);
        dest.writeString(grade != null ? grade : "Unknown Grade");
        dest.writeString(size != null ? size : "Unknown Size");
        dest.writeString(heatNo != null ? heatNo : "Unknown Heat No");
        dest.writeInt(noOfCoils);
        dest.writeString(qty != null ? qty : "0");
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<Screw_Class> CREATOR = new Parcelable.Creator<Screw_Class>() {
        @Override
        public Screw_Class createFromParcel(Parcel in) {
            return new Screw_Class(in);
        }

        @Override
        public Screw_Class[] newArray(int size) {
            return new Screw_Class[size];
        }
    };
}
