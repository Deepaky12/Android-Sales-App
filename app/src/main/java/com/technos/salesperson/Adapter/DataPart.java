package com.technos.salesperson.Adapter;

public class DataPart {
    private String paramName;
    private byte[] content; // Use byte[] for content instead of File
    private String fileName;

    // Constructor to accept byte[] content instead of File
    public DataPart(String paramName, byte[] content, String fileName) {
        this.paramName = paramName;
        this.content = content;
        this.fileName = fileName;
    }

    // Getter for paramName
    public String getParamName() {
        return paramName;
    }

    // Getter for content (byte[] data)
    public byte[] getContent() {
        return content;
    }

    // Getter for fileName
    public String getFileName() {
        return fileName;
    }
}
