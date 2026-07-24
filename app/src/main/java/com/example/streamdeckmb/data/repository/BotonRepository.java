package com.example.streamdeckmb.data.repository;

import com.example.streamdeckmb.data.model.Boton;
import com.example.streamdeckmb.data.model.Respuesta;
import com.example.streamdeckmb.data.remote.ApiService;
import com.example.streamdeckmb.data.remote.RetrofitClient;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BotonRepository {

    public interface BotonCallback {
        void onSuccess(List<Boton> botones);

        void onError(String mensaje);
    }

    private final ApiService apiService;
    private final Gson gson;

    public BotonRepository() {
        this.apiService = RetrofitClient.getApiService();
        this.gson = new Gson();
    }

    public void listarPorPerfil(int idPerfil, BotonCallback callback) {
        apiService.listarBotonesPorPerfil(idPerfil).enqueue(new Callback<Respuesta>() {
            @Override
            public void onResponse(Call<Respuesta> call, Response<Respuesta> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    callback.onError("Error al obtener botones (" + response.code() + ")");
                    return;
                }

                Respuesta cuerpo = response.body();
                if (Boolean.FALSE.equals(cuerpo.getSuccess())) {
                    callback.onError(cuerpo.getMessage() != null
                            ? cuerpo.getMessage()
                            : "No se pudieron obtener los botones");
                    return;
                }

                callback.onSuccess(parseBotones(cuerpo.getData()));
            }

            @Override
            public void onFailure(Call<Respuesta> call, Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Error de conexión");
            }
        });
    }

    private List<Boton> parseBotones(Object data) {
        if (data == null) {
            return Collections.emptyList();
        }
        Type type = new TypeToken<List<Boton>>() {
        }.getType();
        return gson.fromJson(gson.toJson(data), type);
    }
}
