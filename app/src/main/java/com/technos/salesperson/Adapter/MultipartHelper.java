//package com.example.salesperson.Adapter;
//
//import java.io.ByteArrayOutputStream;
//import java.io.IOException;
//import java.io.OutputStream;
//import java.util.Map;
//
//public class MultipartHelper {
//
//    public static final String BOUNDARY = "boundary";
//
//    public static void writeMultipartBody(OutputStream outputStream, Map<String, String> params, Map<String, MultipartRequest.DataPart> data) throws IOException {
//        ByteArrayOutputStream bos = new ByteArrayOutputStream();
//        String boundary = BOUNDARY;
//
//        // Write parameters
//        for (Map.Entry<String, String> entry : params.entrySet()) {
//            bos.write(("--" + boundary + "\r\n").getBytes());
//            bos.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"\r\n").getBytes());
//            bos.write("\r\n".getBytes());
//            bos.write(entry.getValue().getBytes());
//            bos.write("\r\n".getBytes());
//        }
//
//        // Write file data
//        for (Map.Entry<String, MultipartRequest.DataPart> entry : data.entrySet()) {
//            MultipartRequest.DataPart dataPart = entry.getValue();
//            bos.write(("--" + boundary + "\r\n").getBytes());
//            bos.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"; filename=\"" + dataPart.fileName + "\"\r\n").getBytes());
//            bos.write(("Content-Type: " + dataPart.type + "\r\n").getBytes());
//            bos.write("\r\n".getBytes());
//            bos.write(dataPart.data);
//            bos.write("\r\n".getBytes());
//        }
//
//        bos.write(("--" + boundary + "--\r\n").getBytes());
//        outputStream.write(bos.toByteArray());
//    }
//}
