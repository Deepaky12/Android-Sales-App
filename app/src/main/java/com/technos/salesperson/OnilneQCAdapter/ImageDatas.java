package com.technos.salesperson.OnilneQCAdapter;

import java.io.Serializable;

public class ImageDatas implements Serializable {
    public String base64Image;
    public int srno;
    public String time1;

    // Constructor with base64Image, srno, and time1
    public ImageDatas(String base64Image, int srno, String time1) {
        this.base64Image = base64Image;
        this.srno = srno;
        this.time1 = time1;
    }
}
