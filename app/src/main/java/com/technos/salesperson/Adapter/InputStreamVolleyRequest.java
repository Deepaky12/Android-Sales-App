package com.technos.salesperson.Adapter;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;

public class InputStreamVolleyRequest extends Request<InputStream> {
    private final Response.Listener<InputStream> mListener;

    public InputStreamVolleyRequest(int method, String url, Response.Listener<InputStream> listener,
                                    Response.ErrorListener errorListener) {
        super(method, url, errorListener);
        mListener = listener;
    }

    @Override
    protected void deliverResponse(InputStream response) {
        mListener.onResponse(response);
    }

    @Override
    protected Response<InputStream> parseNetworkResponse(NetworkResponse response) {
        // Convert byte array to InputStream and return the InputStream
        InputStream inputStream = new ByteArrayInputStream(response.data);
        return Response.success(inputStream, HttpHeaderParser.parseCacheHeaders(response));
    }

    @Override
    public Map<String, String> getHeaders() throws AuthFailureError {
        // You can override this method to provide custom headers if needed
        return super.getHeaders();
    }
}

