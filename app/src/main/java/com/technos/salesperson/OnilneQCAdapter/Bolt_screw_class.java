package com.technos.salesperson.OnilneQCAdapter;

import android.os.Parcel;
import android.os.Parcelable;

import java.math.BigDecimal;

public class Bolt_screw_class implements Parcelable {

    private int srNo; // SrNo field (added for serial number)
    private String taskid; // TaskID
    private String taskdesc; // TaskDesc
    private BigDecimal k_min; // Min
    private BigDecimal k_max; // Max
    private BigDecimal act_max1; // ActMax1 (replaced act_max)
    private BigDecimal act_max2; // New ActMax2 field
    private String remark_box; // Remark
    private String time_box; // Time (Keep this as a String)
    private String qty; // New Quantity field
    private String result; // New Result field
    private BigDecimal ONQCID; // New ONQCID field


    // Updated constructor to include result
    public Bolt_screw_class(int srNo, String taskid, String taskdesc,
                            BigDecimal k_min, BigDecimal k_max,
                            BigDecimal act_max1, BigDecimal act_max2,
                            String remark_box, String time_box,
                            String qty, String result,
                            BigDecimal ONQCID) {

        this.srNo = srNo;
        this.taskid = taskid;
        this.taskdesc = taskdesc;
        this.k_min = k_min != null ? k_min : BigDecimal.ZERO;
        this.k_max = k_max != null ? k_max : BigDecimal.ZERO;
        this.act_max1 = act_max1 != null ? act_max1 : BigDecimal.ZERO;
        this.act_max2 = act_max2 != null ? act_max2 : BigDecimal.ZERO;
        this.remark_box = remark_box != null ? remark_box : "No remark";
        this.time_box = time_box != null ? time_box : "No time";
        this.qty = qty != null ? qty : "0";
        this.result = result != null ? result : "No result";
        this.ONQCID = ONQCID != null ? ONQCID : BigDecimal.ZERO;
    }


    // Getter and setter methods
    public int getSrNo() {
        return srNo;
    }

    public void setSrNo(int srNo) {
        this.srNo = srNo;
    }

    public String getTaskid() {
        return taskid;
    }

    public void setTaskid(String taskid) {
        this.taskid = taskid;
    }

    public String getTaskdesc() {
        return taskdesc;
    }

    public void setTaskdesc(String taskdesc) {
        this.taskdesc = taskdesc;
    }

    public BigDecimal getK_min() {
        return k_min;
    }

    public void setK_min(BigDecimal k_min) {
        this.k_min = k_min != null ? k_min : BigDecimal.ZERO;
    }

    public BigDecimal getK_max() {
        return k_max;
    }

    public void setK_max(BigDecimal k_max) {
        this.k_max = k_max != null ? k_max : BigDecimal.ZERO;
    }

    public BigDecimal getAct_max1() {
        return act_max1;
    }

    public void setAct_max1(BigDecimal act_max1) {
        this.act_max1 = act_max1 != null ? act_max1 : BigDecimal.ZERO;
    }

    public BigDecimal getAct_max2() {
        return act_max2;
    }

    public void setAct_max2(BigDecimal act_max2) {
        this.act_max2 = act_max2 != null ? act_max2 : BigDecimal.ZERO;
    }

    public String getRemark_box() {
        return remark_box;
    }

    public void setRemark_box(String remark_box) {
        this.remark_box = remark_box != null ? remark_box : "No remark";
    }

    public String getTime_box() {
        return time_box;
    }

    public void setTime_box(String time_box) {
        this.time_box = time_box != null ? time_box : "No time";
    }

    public String getQty() {
        return qty;
    }

    public void setQty(String qty) {
        this.qty = qty != null ? qty : "0";
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result != null ? result : "No result";
    }

    public BigDecimal getONQCID() {
        return ONQCID;
    }

    public void setONQCID(BigDecimal ONQCID) {
        this.ONQCID = ONQCID != null ? ONQCID : BigDecimal.ZERO;
    }


    // Helper method to ensure only valid numeric strings are passed to BigDecimal
    private BigDecimal parseBigDecimal(String value) {
        try {
            return new BigDecimal(value != null && isNumeric(value) ? value : "0");
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    // Helper method to check if a string is numeric
    private boolean isNumeric(String str) {
        try {
            new BigDecimal(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Parcelable implementation
    protected Bolt_screw_class(Parcel in) {
        srNo = in.readInt();
        taskid = in.readString();
        taskdesc = in.readString();
        k_min = parseBigDecimal(in.readString());
        k_max = parseBigDecimal(in.readString());
        act_max1 = parseBigDecimal(in.readString());
        act_max2 = parseBigDecimal(in.readString());
        remark_box = in.readString();
        time_box = in.readString();
        qty = in.readString();
        result = in.readString(); // Reading result from the parcel
        ONQCID = parseBigDecimal(in.readString()); // ✅ NEW
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(srNo);
        dest.writeString(taskid);
        dest.writeString(taskdesc);
        dest.writeString(k_min != null ? k_min.toString() : "0");
        dest.writeString(k_max != null ? k_max.toString() : "0");
        dest.writeString(act_max1 != null ? act_max1.toString() : "0");
        dest.writeString(act_max2 != null ? act_max2.toString() : "0");
        dest.writeString(remark_box != null ? remark_box : "No remark");
        dest.writeString(time_box != null ? time_box : "No time");
        dest.writeString(qty != null ? qty : "0");
        dest.writeString(result != null ? result : "No result"); // Writing result to the parcel
        dest.writeString(ONQCID != null ? ONQCID.toString() : "0"); // ✅ NEW
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Bolt_screw_class> CREATOR = new Creator<Bolt_screw_class>() {
        @Override
        public Bolt_screw_class createFromParcel(Parcel in) {
            return new Bolt_screw_class(in);
        }

        @Override
        public Bolt_screw_class[] newArray(int size) {
            return new Bolt_screw_class[size];
        }
    };
}
