package com.simats.fitnesschallenge.service;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.util.concurrent.TimeUnit;

import okhttp3.JavaNetCookieJar; // ADD THIS IMPORT
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // IMPORTANT: I recommend changing this to your direct Wi-Fi IP address
    // to avoid any tunnel-related issues we saw before.
    // Example: "http://192.168.1.5/fitness/"
    private static final String BASE_URL = "http://10.191.148.125/fitness/";
    private static Retrofit retrofit;

    private static Retrofit getInstance() {
        if (retrofit == null) {

            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // --- THIS IS THE CRUCIAL UPDATE ---
            // Create a CookieManager. This will automatically handle session cookies.
            CookieManager cookieManager = new CookieManager();
            cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL);

            // Build an OkHttpClient and attach the CookieManager (the "cookie jar").
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .cookieJar(new JavaNetCookieJar(cookieManager)) // This line enables sessions
                    .addInterceptor(loggingInterceptor)
                    .build();
            // ------------------------------------

            // Build Retrofit with the new, session-aware OkHttpClient
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static ApiService getService() {
        return getInstance().create(ApiService.class);
    }
}