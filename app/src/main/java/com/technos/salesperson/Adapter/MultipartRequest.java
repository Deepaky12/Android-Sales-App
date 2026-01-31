package com.technos.salesperson.Adapter;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.AuthFailureError;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MultipartRequest extends Request<String> {
    private final Response.Listener<String> listener;
    private final HashMap<String, String> params;
    private final List<DataPart> files;
    private final Context context;
    private static final String BOUNDARY = "----WebKitFormBoundary7MA4YWxkTrZu0gW"; // Unique boundary

    // Constructor
    public MultipartRequest(String url, Response.Listener<String> listener,
                            Response.ErrorListener errorListener, HashMap<String, String> params,
                            List<DataPart> files, Context context) {
        super(Method.POST, url, errorListener);
        this.listener = listener;
        this.params = params;
        this.files = files;
        this.context = context;
    }

    // Method to generate the body of the multipart request
    @Override
    public byte[] getBody() {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            // Write parameters (key-value pairs)
            for (Map.Entry<String, String> entry : params.entrySet()) {
                bos.write(("--" + BOUNDARY + "\r\n").getBytes());
                bos.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"\r\n").getBytes());
                bos.write("\r\n".getBytes());
                bos.write(entry.getValue().getBytes());
                bos.write("\r\n".getBytes());
            }

            // Write file data for each DataPart in the files list
            for (DataPart dataPart : files) {
                bos.write(("--" + BOUNDARY + "\r\n").getBytes());
                bos.write(("Content-Disposition: form-data; name=\"" + dataPart.getParamName() + "\"; filename=\"" + dataPart.getFileName() + "\"\r\n").getBytes());
                bos.write(("Content-Type: application/octet-stream\r\n").getBytes());
                bos.write("\r\n".getBytes());
                bos.write(dataPart.getContent());  // Write the file content (byte[])
                bos.write("\r\n".getBytes());
            }

            bos.write(("--" + BOUNDARY + "--\r\n").getBytes());
        } catch (Exception e) {
            Log.e("MultipartRequest", "Error creating request body", e);
        }
        return bos.toByteArray();
    }

    // Method to set headers (Content-Type with boundary)
    @Override
    public Map<String, String> getHeaders() throws AuthFailureError {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "multipart/form-data; boundary=" + BOUNDARY);
        return headers;
    }

    // Method to parse the network response
    @Override
    protected Response<String> parseNetworkResponse(NetworkResponse response) {
        String responseString;
        try {
            responseString = new String(response.data, HttpHeaderParser.parseCharset(response.headers));
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        return Response.success(responseString, HttpHeaderParser.parseCacheHeaders(response));
    }

    // Method to deliver the response
    @Override
    protected void deliverResponse(String response) {
        listener.onResponse(response);
    }


    // Helper method to convert URI to byte array (for image data)
    // Helper method to convert URI to byte array (for image data)
    private byte[] getImageBytes(Uri uri) {
        try (InputStream inputStream = context.getContentResolver().openInputStream(uri);
             ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                byteBuffer.write(buffer, 0, len);
            }
            return byteBuffer.toByteArray();
        } catch (Exception e) {
            Log.e("MultipartRequest", "Error reading image from URI: " + uri, e);
            return null;
        }
    }

    // Helper method to convert a file to byte[] for the image
    private byte[] getFileBytes(File imageFile) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (FileInputStream fileInputStream = new FileInputStream(imageFile)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = fileInputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, length);
            }
            return byteArrayOutputStream.toByteArray();  // Return byte[] representing the file content
        } catch (Exception e) {
            Log.e("MultipartRequest", "Error converting image file to byte[]", e);
            return null;
        }
    }
}
