package com.example.streamdeckmb.data.repository;

import com.example.streamdeckmb.data.model.Perfil;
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

public class PerfilRepository {

    public interface PerfilCallback {
        void onSuccess(List<Perfil> perfiles);

        void onError(String mensaje);
    }

    private final ApiService apiService;
    private final Gson gson;

    public PerfilRepository() {
        this.apiService = RetrofitClient.getApiService();
        this.gson = new Gson();
    }

    public void listarPorUsuario(int idUsuario, PerfilCallback callback) {
        apiService.listarPerfilesPorUsuario(idUsuario).enqueue(new Callback<Respuesta>() {
            @Override
            public void onResponse(Call<Respuesta> call, Response<Respuesta> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    callback.onError("Error al obtener perfiles (" + response.code() + ")");
                    return;
                }

                Respuesta cuerpo = response.body();
                if (Boolean.FALSE.equals(cuerpo.getSuccess())) {
                    callback.onError(cuerpo.getMessage() != null
                            ? cuerpo.getMessage()
                            : "No se pudieron obtener los perfiles");
                    return;
                }

                callback.onSuccess(parsePerfiles(cuerpo.getData()));
            }

            @Override
            public void onFailure(Call<Respuesta> call, Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Error de conexión");
            }
        });
    }

    private List<Perfil> parsePerfiles(Object data) {
        if (data == null) {
            return Collections.emptyList();
        }
        Type type = new TypeToken<List<Perfil>>() {
        }.getType();
        return gson.fromJson(gson.toJson(data), type);
    }
}
