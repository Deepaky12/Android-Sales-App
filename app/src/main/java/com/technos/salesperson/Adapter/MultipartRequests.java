
package com.technos.salesperson.Adapter;
import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.util.Map;

public class MultipartRequests extends Request<String> {
    private final Map<String, String> params;
    private final Map<String, File> files;
    private final Response.Listener<String> listener;
    private static final String BOUNDARY = "Boundary" + Long.toHexString(System.currentTimeMillis());

    public MultipartRequests(String url, Map<String, String> params, Map<String, File> files,
                             Response.Listener<String> listener, Response.ErrorListener errorListener) {
        super(Method.POST, url, errorListener);
        this.params = params;
        this.files = files;
        this.listener = listener;
    }

    @Override
    protected Map<String, String> getParams() {
        return null; // We handle params in the writeBody method
    }

    @Override
    public String getBodyContentType() {
        return "multipart/form-data; boundary=" + BOUNDARY;
    }

    @Override
    protected Response<String> parseNetworkResponse(NetworkResponse response) {
        String jsonResponse;
        try {
            jsonResponse = new String(response.data, HttpHeaderParser.parseCharset(response.headers));
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        return Response.success(jsonResponse, HttpHeaderParser.parseCacheHeaders(response));
    }

    @Override
    protected void deliverResponse(String response) {
        listener.onResponse(response);
    }

    @Override
    public byte[] getBody() throws AuthFailureError {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            writeBody(bos);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return bos.toByteArray();
    }

    protected void writeBody(OutputStream outputStream) throws IOException {
        // Write parameters
        for (Map.Entry<String, String> entry : params.entrySet()) {
            outputStream.write(("--" + BOUNDARY + "\r\n").getBytes());
            outputStream.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"\r\n").getBytes());
            outputStream.write("\r\n".getBytes());
            outputStream.write((entry.getValue() + "\r\n").getBytes());
        }

        // Write files
        for (Map.Entry<String, File> entry : files.entrySet()) {
            File file = entry.getValue();
            if (file != null && file.exists()) {
                outputStream.write(("--" + BOUNDARY + "\r\n").getBytes());
                outputStream.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"; filename=\"" + file.getName() + "\"\r\n").getBytes());
                outputStream.write("Content-Type: application/octet-stream\r\n\r\n".getBytes());

                try (FileInputStream fileInputStream = new FileInputStream(file)) {
                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                }
                outputStream.write("\r\n".getBytes());
            }
        }

        outputStream.write(("--" + BOUNDARY + "--\r\n").getBytes());
    }
}
