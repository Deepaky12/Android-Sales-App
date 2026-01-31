package com.technos.salesperson.Adapter;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class VolleyMultipartRequests extends Request<String> {

    private final Response.Listener<String> mListener;
    private final Map<String, String> mParams; // Store form fields
    private final Map<String, DataPart> mByteData; // Store files

    private static final String MULTIPART_FORM_DATA = "multipart/form-data";

    // Constructor to initialize the request
    public VolleyMultipartRequests(int method, String url, Response.Listener<String> listener, Response.ErrorListener errorListener) {
        super(method, url, errorListener);
        this.mListener = listener;
        this.mParams = new HashMap<>();
        this.mByteData = new HashMap<>();
    }

    // Method to add form fields to the request
    public void addFormField(String key, String value) {
        mParams.put(key, value);
    }

    // Method to add file data (image, documents, etc.) to the request
    public void addFileData(String key, DataPart dataPart) {
        mByteData.put(key, dataPart);
    }

    @Override
    public Map<String, String> getHeaders() throws AuthFailureError {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", MULTIPART_FORM_DATA);
        return headers;
    }

    @Override
    public String getBodyContentType() {
        return MULTIPART_FORM_DATA;
    }

    @Override
    public byte[] getBody() throws AuthFailureError {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            writeMultipartData(byteArrayOutputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return byteArrayOutputStream.toByteArray();
    }

    private void writeMultipartData(ByteArrayOutputStream byteArrayOutputStream) throws IOException {
        String boundary = "----WebKitFormBoundary7MA4YWxkTrZu0gW";
        String delimiter = "\r\n";
        String twoHyphens = "--";

        // Write form parameters
        for (Map.Entry<String, String> entry : mParams.entrySet()) {
            byteArrayOutputStream.write((twoHyphens + boundary + delimiter).getBytes());
            byteArrayOutputStream.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"" + delimiter).getBytes());
            byteArrayOutputStream.write(("Content-Type: text/plain; charset=UTF-8" + delimiter).getBytes());
            byteArrayOutputStream.write(delimiter.getBytes());
            byteArrayOutputStream.write(entry.getValue().getBytes());
            byteArrayOutputStream.write(delimiter.getBytes());
        }

        // Write file data (image or other file types)
        for (Map.Entry<String, DataPart> entry : mByteData.entrySet()) {
            byteArrayOutputStream.write((twoHyphens + boundary + delimiter).getBytes());
            byteArrayOutputStream.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"; filename=\"" + entry.getValue().getFileName() + "\"" + delimiter).getBytes());
            byteArrayOutputStream.write(("Content-Type: " + entry.getValue().getType() + delimiter).getBytes());
            byteArrayOutputStream.write(delimiter.getBytes());
            byteArrayOutputStream.write(entry.getValue().getContent());
            byteArrayOutputStream.write(delimiter.getBytes());
        }

        // End of multipart data
        byteArrayOutputStream.write((twoHyphens + boundary + twoHyphens + delimiter).getBytes());
    }

    @Override
    protected Response<String> parseNetworkResponse(NetworkResponse response) {
        String jsonResponse = new String(response.data);
        return Response.success(jsonResponse, HttpHeaderParser.parseCacheHeaders(response));
    }

    @Override
    protected void deliverResponse(String response) {
        mListener.onResponse(response);
    }

    // Helper class to store file data (name, type, content)
    public static class DataPart {
        private String fileName;
        private String type;
        private byte[] content;

        public DataPart(String fileName, String type, byte[] content) {
            this.fileName = fileName;
            this.type = type;
            this.content = content;
        }

        public String getFileName() {
            return fileName;
        }

        public String getType() {
            return type;
        }

        public byte[] getContent() {
            return content;
        }
    }
}
