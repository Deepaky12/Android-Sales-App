package com.technos.salesperson.Adapter;

public class GlobalVars {

    // Global variables to hold the token, token type, and expiration time
    private static String accessToken = null;
    private static String tokenType = null;
    private static int expiresIn = 0;

    // Private constructor to prevent instantiation
    private GlobalVars() {}

    // Get the access token
    public static String getAccessToken() {
        return accessToken;
    }

    // Set the access token
    public static void setAccessToken(String accessToken) {
        GlobalVars.accessToken = accessToken;
    }

    // Get the token type
    public static String getTokenType() {
        return tokenType;
    }

    // Set the token type
    public static void setTokenType(String tokenType) {
        GlobalVars.tokenType = tokenType;
    }

    // Get the expires_in value
    public static int getExpiresIn() {
        return expiresIn;
    }

    // Set the expires_in value
    public static void setExpiresIn(int expiresIn) {
        GlobalVars.expiresIn = expiresIn;
    }
}
