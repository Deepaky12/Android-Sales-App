package com.technos.salesperson.OnilneQCAdapter;

import android.os.Parcel;
import android.os.Parcelable;

public class Rm_insp_1 implements Parcelable {

    private int srNo; // SrNo
    private String sizeMin; // Size Min
    private String sizeMax; // Size Max
    private String cr; // Cr
    private String ni; // Ni
    private String mo; // Mo

    // Updated constructor
    public Rm_insp_1(int srNo, String sizeMin, String sizeMax, String cr, String ni, String mo) {
        this.srNo = srNo;
        this.sizeMin = sizeMin != null ? sizeMin : "Unknown Size Min";
        this.sizeMax = sizeMax != null ? sizeMax : "Unknown Size Max";
        this.cr = cr != null ? cr : "Unknown Cr";
        this.ni = ni != null ? ni : "Unknown Ni";
        this.mo = mo != null ? mo : "Unknown Mo";
    }

    // Getter and setter methods
    public int getSrNo() {
        return srNo;
    }

    public void setSrNo(int srNo) {
        this.srNo = srNo;
    }

    public String getSizeMin() {
        return sizeMin;
    }

    public void setSizeMin(String sizeMin) {
        this.sizeMin = sizeMin != null ? sizeMin : "Unknown Size Min";
    }

    public String getSizeMax() {
        return sizeMax;
    }

    public void setSizeMax(String sizeMax) {
        this.sizeMax = sizeMax != null ? sizeMax : "Unknown Size Max";
    }

    public String getCr() {
        return cr;
    }

    public void setCr(String cr) {
        this.cr = cr != null ? cr : "Unknown Cr";
    }

    public String getNi() {
        return ni;
    }

    public void setNi(String ni) {
        this.ni = ni != null ? ni : "Unknown Ni";
    }

    public String getMo() {
        return mo;
    }

    public void setMo(String mo) {
        this.mo = mo != null ? mo : "Unknown Mo";
    }

    // Parcelable implementation
    protected Rm_insp_1(Parcel in) {
        srNo = in.readInt();
        sizeMin = in.readString();
        sizeMax = in.readString();
        cr = in.readString();
        ni = in.readString();
        mo = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(srNo);
        dest.writeString(sizeMin != null ? sizeMin : "Unknown Size Min");
        dest.writeString(sizeMax != null ? sizeMax : "Unknown Size Max");
        dest.writeString(cr != null ? cr : "Unknown Cr");
        dest.writeString(ni != null ? ni : "Unknown Ni");
        dest.writeString(mo != null ? mo : "Unknown Mo");
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<Rm_insp_1> CREATOR = new Parcelable.Creator<Rm_insp_1>() {
        @Override
        public Rm_insp_1 createFromParcel(Parcel in) {
            return new Rm_insp_1(in);
        }

        @Override
        public Rm_insp_1[] newArray(int size) {
            return new Rm_insp_1[size];
        }
    };
}
