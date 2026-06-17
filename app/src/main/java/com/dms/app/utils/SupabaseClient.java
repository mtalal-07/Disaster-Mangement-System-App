package com.dms.app.utils;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.MediaType;
import okhttp3.RequestBody;

import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Supabase Client Configuration
 * Simple HTTP client for Supabase operations
 */
public class SupabaseClient {

    private static SupabaseClient instance;
    private final String supabaseUrl;
    private final String supabaseKey;
    private final OkHttpClient client;

    private SupabaseClient() {
        this.supabaseUrl = Constants.SUPABASE_URL;
        this.supabaseKey = Constants.SUPABASE_ANON_KEY;

        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    public static synchronized SupabaseClient getInstance() {
        if (instance == null) {
            instance = new SupabaseClient();
        }
        return instance;
    }

    /**
     * Make a GET request to Supabase
     */
    public String get(String table) throws IOException {
        return getWithToken(table, supabaseKey);
    }

    /**
     * Make a GET request to Supabase with a Bearer token
     */
    public String getWithToken(String table, String bearerToken) throws IOException {
        String url = supabaseUrl + "/rest/v1/" + table;

        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", "Bearer " + bearerToken)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (response.isSuccessful()) {
                return responseBody;
            } else {
                throw new IOException("Request failed: " + response.code() + " - " + response.message() + " " + responseBody);
            }
        }
    }

    /**
     * Make a POST request to Supabase REST API
     */
    public String post(String table, String jsonData) throws IOException {
        return postWithToken(table, jsonData, supabaseKey);
    }

    /**
     * Make an authenticated POST request to Supabase REST API
     */
    public String postWithToken(String table, String jsonData, String bearerToken) throws IOException {
        String url = supabaseUrl + "/rest/v1/" + table;

        android.util.Log.d("SupabaseClient", "PostWithToken URL: " + url);
        android.util.Log.d("SupabaseClient", "PostWithToken Body: " + jsonData);
        android.util.Log.d("SupabaseClient", "PostWithToken Token: " + (bearerToken != null ? "present" : "NULL"));

        RequestBody body = RequestBody.create(jsonData, MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", "Bearer " + bearerToken)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            android.util.Log.d("SupabaseClient", "PostWithToken Response Code: " + response.code());
            android.util.Log.d("SupabaseClient", "PostWithToken Response Body: " + responseBody);
            
            if (response.isSuccessful()) {
                // Return body if present, otherwise return a success indicator
                return responseBody.isEmpty() ? "{\"success\":true}" : responseBody;
            } else {
                String errorMsg = "Request failed: " + response.code() + " - " + response.message() + " " + responseBody;
                android.util.Log.e("SupabaseClient", errorMsg);
                throw new IOException(errorMsg);
            }
        }
    }

    /**
     * Make a POST request to Supabase Auth API
     */
    public String postAuth(String path, String jsonData) throws IOException {
        String url = supabaseUrl + "/auth/v1/" + path;
        
        android.util.Log.d("SupabaseClient", "PostAuth URL: " + url);
        android.util.Log.d("SupabaseClient", "PostAuth Body: " + jsonData);
        android.util.Log.d("SupabaseClient", "PostAuth API Key: " + supabaseKey.substring(0, 20) + "...");

        RequestBody body = RequestBody.create(jsonData, MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            android.util.Log.d("SupabaseClient", "PostAuth Response Code: " + response.code());
            android.util.Log.d("SupabaseClient", "PostAuth Response Body: " + responseBody);
            
            if (response.code() == 403) {
                String errorMsg = "Auth API Key does not have permission. Make sure 'Allow signup' is enabled for anonymous users in Supabase Auth settings. Response: " + responseBody;
                android.util.Log.e("SupabaseClient", errorMsg);
                throw new IOException(errorMsg);
            }
            
            if (response.isSuccessful()) {
                return responseBody;
            } else {
                String errorMsg = "Auth request failed: " + response.code() + " - " + response.message() + " " + responseBody;
                android.util.Log.e("SupabaseClient", errorMsg);
                throw new IOException(errorMsg);
            }
        }
    }

    /**
     * Make a PUT request to Supabase
     */
    public String put(String table, String jsonData, String id) throws IOException {
        String url = supabaseUrl + "/rest/v1/" + table + "?id=eq." + id;

        RequestBody body = RequestBody.create(jsonData, MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url(url)
                .put(body)
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (response.isSuccessful()) {
                return responseBody.isEmpty() ? "{\"success\":true}" : responseBody;
            } else {
                throw new IOException("Request failed: " + response.code() + " - " + responseBody);
            }
        }
    }

    /**
     * Make a PATCH request to Supabase (partial update)
     */
    public String patch(String table, String jsonData, String filter) throws IOException {
        String url = supabaseUrl + "/rest/v1/" + table + "?" + filter;

        RequestBody body = RequestBody.create(jsonData, MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url(url)
                .patch(body)
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (response.isSuccessful()) {
                return responseBody.isEmpty() ? "{\"success\":true}" : responseBody;
            } else {
                throw new IOException("Patch failed: " + response.code() + " - " + responseBody);
            }
        }
    }

    /**
     * Make a DELETE request to Supabase
     */
    public boolean delete(String table, String filter) throws IOException {
        String url = supabaseUrl + "/rest/v1/" + table + "?" + filter;

        Request request = new Request.Builder()
                .url(url)
                .delete()
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            return response.isSuccessful();
        }
    }

    /**
     * Make a GET request with a custom query string
     */
    public String getWithQuery(String table, String query) throws IOException {
        String url = supabaseUrl + "/rest/v1/" + table + "?" + query;

        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (response.isSuccessful()) {
                return responseBody;
            } else {
                throw new IOException("Request failed: " + response.code() + " - " + responseBody);
            }
        }
    }
}