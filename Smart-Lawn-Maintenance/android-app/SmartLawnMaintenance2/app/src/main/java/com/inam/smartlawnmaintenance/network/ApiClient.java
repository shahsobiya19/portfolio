package com.inam.smartlawnmaintenance.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    /*
     * Android Emulator
     * localhost = 10.0.2.2
     *
     * Real Phone
     * Replace with your PC's IP address
     *
     * Example:
     * http://192.168.1.5:8000/
     */

    private static final String BASE_URL =
            "http://10.178.238.212:8000/";

    private static Retrofit retrofit;

    public static Retrofit getClient() {

        if (retrofit == null) {

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();

            logging.setLevel( HttpLoggingInterceptor.Level.BODY );

            OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .build();
        }

        return retrofit;
    }

}