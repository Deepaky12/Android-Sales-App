//package com.example.salesperson.Adapter;
//
//import android.content.Context;
//import android.net.Uri;
//import android.util.Log;
//
//import com.android.volley.RequestQueue;
//import com.android.volley.Response;
//import com.android.volley.VolleyError;
//import com.android.volley.toolbox.Volley;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//
//public class payImages {
//
//    private Context context;
//    private RequestQueue requestQueue;
//
//    public payImages(Context context) {
//        this.context = context;
//        this.requestQueue = Volley.newRequestQueue(context);
//    }
//
//    public void uploadImages(ArrayList<Uri> imageUris, HashMap<String, String> params) {
//        String url = "http://172.16.2.128:8080/api/payentdtl1api";
//
//        // Create and add the multipart request
//        MultipartRequest multipartRequest = new MultipartRequest(url,
//                response -> {
//                    // Handle the response
//                    Log.d("Response", response);
//                },
//                error -> {
//                    // Handle error
//                    Log.e("Error", error.toString());
//                },
//                params, imageUris, context); // Pass the list of image URIs and params
//
//        requestQueue.add(multipartRequest);
//    }
//}
