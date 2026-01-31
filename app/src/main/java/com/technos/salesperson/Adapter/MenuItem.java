package com.technos.salesperson.Adapter;

import android.os.Parcel;
import android.os.Parcelable;

public class MenuItem implements Parcelable {
    private String menuDesc;
    private int menuId;
    private int parentId;

    // Constructor
    public MenuItem(String menuDesc, int menuId, int parentId) {
        this.menuDesc = menuDesc;
        this.menuId = menuId;
        this.parentId = parentId;
    }

    // Getters
    public String getMenuDesc() {
        return menuDesc;
    }

    public int getMenuId() {
        return menuId;
    }

    public int getParentId() {
        return parentId;
    }

    // Parcelable implementation
    public MenuItem(Parcel in) {
        menuDesc = in.readString();
        menuId = in.readInt();
        parentId = in.readInt();
    }

    public static final Creator<MenuItem> CREATOR = new Creator<MenuItem>() {
        @Override
        public MenuItem createFromParcel(Parcel in) {
            return new MenuItem(in);
        }

        @Override
        public MenuItem[] newArray(int size) {
            return new MenuItem[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(menuDesc);
        dest.writeInt(menuId);
        dest.writeInt(parentId);
    }
    @Override
    public String toString() {
        return "MenuItem{" +
                "menuDesc='" + menuDesc + '\'' +
                ", menuId=" + menuId +
                ", parentId=" + parentId +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }
}

