package com.example.streamdeckmb.util;

import com.example.streamdeckmb.data.remote.RetrofitClient;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Ejecuta una URL HTTP de forma genérica (fire-and-forget).
 */
public final class UrlExecutor {

    private UrlExecutor() {
    }

    public static void get(String pathOrUrl) {
        String url = ApiConfig.buildUrl(pathOrUrl);
        if (url == null) {
            return;
        }

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        RetrofitClient.getOkHttpClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                // Ignorado
            }

            @Override
            public void onResponse(Call call, Response response) {
                response.close();
            }
        });
    }
}
