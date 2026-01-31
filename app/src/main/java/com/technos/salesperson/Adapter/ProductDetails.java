package com.technos.salesperson.Adapter;

import android.os.Parcel;
import android.os.Parcelable;

import java.math.BigDecimal;

public class ProductDetails implements Parcelable {

    private String product;
    private String invoice;
    private String date;
    private BigDecimal qty;
    private String spinnerOne;
    private String itemno;  // New field added

    // Updated constructor to include itemno
    public ProductDetails(String product, String invoice, String date, BigDecimal qty, String spinnerOne, String itemno) {
        this.product = product;
        this.invoice = invoice;
        this.date = date;
        this.qty = qty;
        this.spinnerOne = spinnerOne;
        this.itemno = itemno;  // Initialize itemno
    }

    // Updated constructor to handle itemno from Parcel
    protected ProductDetails(Parcel in) {
        product = in.readString();
        invoice = in.readString();
        date = in.readString();
        qty = new BigDecimal(in.readString());
        spinnerOne = in.readString();
        itemno = in.readString();  // Read itemno from Parcel
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(product);
        dest.writeString(invoice);
        dest.writeString(date);
        dest.writeString(qty.toString());
        dest.writeString(spinnerOne);
        dest.writeString(itemno);  // Write itemno to Parcel
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<ProductDetails> CREATOR = new Creator<ProductDetails>() {
        @Override
        public ProductDetails createFromParcel(Parcel in) {
            return new ProductDetails(in);
        }

        @Override
        public ProductDetails[] newArray(int size) {
            return new ProductDetails[size];
        }
    };

    // Getters
    public String getProduct() { return product; }
    public String getInvoice() { return invoice; }
    public String getDate() { return date; }
    public BigDecimal getQuantity() { return qty; }
    public String getSpinnerOne() { return spinnerOne; }
    public String getItemno() { return itemno; }  // Getter for itemno

    // Setters
    public void setProduct(String product) { this.product = product; }
    public void setInvoice(String invoice) { this.invoice = invoice; }
    public void setDate(String date) { this.date = date; }
    public void setQuantity(BigDecimal qty) { this.qty = qty; }
    public void setSpinnerOne(String spinnerOne) { this.spinnerOne = spinnerOne; }
    public void setItemno(String itemno) { this.itemno = itemno; }  // Setter for itemno
}
