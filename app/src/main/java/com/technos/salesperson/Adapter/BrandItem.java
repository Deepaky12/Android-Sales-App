package com.technos.salesperson.Adapter;

import android.os.Parcel;
import android.os.Parcelable;

// BrandItem.java - Represents the data model for each item
public class BrandItem implements Parcelable {
    private String brand;
    private String category;
    private String showId;

    // Constructor
    public BrandItem(String brand, String category, String showId) {
        this.brand = brand;
        this.category = category;
        this.showId = showId;
    }

    // Getters and Setters
    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getShowId() {
        return showId;
    }

    public void setShowId(String showId) {
        this.showId = showId;
    }

    // Parcelable implementation
    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(brand);
        dest.writeString(category);
        dest.writeString(showId);
    }

    // Creator field to regenerate the object from a Parcel
    public static final Parcelable.Creator<BrandItem> CREATOR = new Parcelable.Creator<BrandItem>() {
        @Override
        public BrandItem createFromParcel(Parcel in) {
            return new BrandItem(in.readString(), in.readString(), in.readString());
        }

        @Override
        public BrandItem[] newArray(int size) {
            return new BrandItem[size];
        }
    };
}
