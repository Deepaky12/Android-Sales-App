package com.technos.salesperson.ONLINEQCADAPTER;

import android.net.Uri;

public class ImageData {
    private Uri imageUri;
    private String dateTime;

    public ImageData(Uri imageUri, String dateTime) {
        this.imageUri = imageUri;
        this.dateTime = dateTime;
    }

    public Uri getImageUri() {
        return imageUri;
    }

    public String getDateTime() {
        return dateTime;
    }
}

