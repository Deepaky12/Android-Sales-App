package com.technos.salesperson.Adapter;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public abstract class VolleyMultipartRequest extends Request<NetworkResponse> {
    private final Response.Listener<NetworkResponse> mListener;
    private final Map<String, DataPart> mByteData; // For file data
    private final Map<String, String> mStringData; // For string data

    private static final String BOUNDARY = "----WebKitFormBoundary" + System.currentTimeMillis(); // Unique boundary

    public VolleyMultipartRequest(int method, String url,
                                  Response.Listener<NetworkResponse> listener,
                                  Response.ErrorListener errorListener) {
        super(method, url, errorListener);
        mListener = listener;
        mByteData = new HashMap<>();
        mStringData = new HashMap<>();
    }

    // Add string data (such as parameters)
    public void addStringData(String key, String value) {
        mStringData.put(key, value);
    }

    // Add file data (images or other files)
    public void addByteData(String key, DataPart dataPart) {
        mByteData.put(key, dataPart);
    }

    @Override
    protected Map<String, String> getParams() {
        return mStringData; // Return the string data (parameters)
    }

    @Override
    public String getBodyContentType() {
        return "multipart/form-data; boundary=" + BOUNDARY;
    }

    @Override
    public byte[] getBody() {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            // Write string data
            for (Map.Entry<String, String> entry : mStringData.entrySet()) {
                byteArrayOutputStream.write(("--" + BOUNDARY + "\r\n").getBytes());
                byteArrayOutputStream.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"\r\n\r\n").getBytes());
                byteArrayOutputStream.write((entry.getValue() + "\r\n").getBytes());
            }

            // Write byte data (files)
            for (Map.Entry<String, DataPart> entry : mByteData.entrySet()) {
                byteArrayOutputStream.write(("--" + BOUNDARY + "\r\n").getBytes());
                byteArrayOutputStream.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"; filename=\"" + entry.getValue().fileName + "\"\r\n").getBytes());
                byteArrayOutputStream.write(("Content-Type: application/octet-stream\r\n\r\n").getBytes()); // Or change this content type as per your requirement
                byteArrayOutputStream.write(entry.getValue().content);
                byteArrayOutputStream.write("\r\n".getBytes());
            }

            byteArrayOutputStream.write(("--" + BOUNDARY + "--\r\n").getBytes());
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            // Handle IOException as needed
            throw new RuntimeException("Error creating request body", e);
        }
    }

    @Override
    protected Response<NetworkResponse> parseNetworkResponse(NetworkResponse response) {
        return Response.success(response, HttpHeaderParser.parseCacheHeaders(response));
    }

    @Override
    protected void deliverResponse(NetworkResponse response) {
        mListener.onResponse(response); // Send the response to the listener
    }

    protected abstract Map<String, DataPart> getByteData();

    public static class DataPart {
        private String paramName;
        private byte[] content;
        private String fileName;

        public DataPart(String paramName, File file, String fileName) {
            this.paramName = paramName;
            this.fileName = fileName;
            try {
                this.content = readFile(file); // Read file content into a byte array
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        public String getParamName() {
            return paramName;
        }

        public byte[] getContent() {
            return content;
        }

        public String getFileName() {
            return fileName;
        }

        // Helper method to read file content into byte array
        private byte[] readFile(File file) throws IOException {
            FileInputStream fis = null;
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try {
                fis = new FileInputStream(file);
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    bos.write(buffer, 0, bytesRead);
                }
            } finally {
                if (fis != null) {
                    fis.close();
                }
            }
            return bos.toByteArray();
        }
    }
}
