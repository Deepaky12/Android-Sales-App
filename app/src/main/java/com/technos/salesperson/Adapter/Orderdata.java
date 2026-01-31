package com.technos.salesperson.Adapter;

import android.os.Parcel;
import android.os.Parcelable;

import java.math.BigDecimal;

public class Orderdata implements Parcelable {
    private String uom; // Unit of Measurement
    private BigDecimal returnQuantity; // Quantity to return
    private String remark; // Discount type or remark (could be used for Discount)
    private String productName; // Product name
    private BigDecimal discount; // Discount as BigDecimal
    private BigDecimal percentage; // Percentage (as BigDecimal)
    private String itemNo; // New field for item number

    // Constructor with the new 'itemNo' field
    public Orderdata(String uom, BigDecimal returnQuantity, String remark, String productName,
                     BigDecimal discount, BigDecimal percentage, String itemNo) {
        this.uom = uom;
        this.returnQuantity = returnQuantity;
        this.remark = remark;
        this.productName = productName;
        this.discount = discount; // Store discount as BigDecimal
        this.percentage = percentage; // Store percentage as BigDecimal
        this.itemNo = itemNo; // Initialize itemNo
    }

    // Getters
    public String getUom() {
        return uom;
    }

    public BigDecimal getReturnQuantity() {
        return returnQuantity;
    }

    public String getRemark() {
        return remark;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public String getItemNo() {
        return itemNo;
    }

    // Setters
    public void setUom(String uom) {
        this.uom = uom;
    }

    public void setReturnQuantity(BigDecimal returnQuantity) {
        this.returnQuantity = returnQuantity;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public void setItemNo(String itemNo) {
        this.itemNo = itemNo;
    }

    // Implementing Parcelable methods
    protected Orderdata(Parcel in) {
        uom = in.readString();
        returnQuantity = new BigDecimal(in.readString());
        remark = in.readString();
        productName = in.readString();
        discount = new BigDecimal(in.readString()); // Read BigDecimal as String
        percentage = new BigDecimal(in.readString()); // Read BigDecimal as String for percentage
        itemNo = in.readString(); // Read itemNo
    }

    // Parcelable CREATOR
    public static final Creator<Orderdata> CREATOR = new Creator<Orderdata>() {
        @Override
        public Orderdata createFromParcel(Parcel in) {
            return new Orderdata(in);
        }

        @Override
        public Orderdata[] newArray(int size) {
            return new Orderdata[size];
        }
    };

    // Write to Parcel
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(uom);
        dest.writeString(returnQuantity.toString());
        dest.writeString(remark);
        dest.writeString(productName);
        dest.writeString(discount.toString()); // Write BigDecimal as String
        dest.writeString(percentage.toString()); // Write BigDecimal as String for percentage
        dest.writeString(itemNo); // Write itemNo
    }

    // Describe contents (used for parcelable objects that might contain file descriptors, not needed in this case)
    @Override
    public int describeContents() {
        return 0;
    }
}
