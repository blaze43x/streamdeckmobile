package com.example.streamdeckmb.data.remote;

import com.example.streamdeckmb.data.model.Respuesta;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ApiService {

    @GET("api/boton/perfil/{idPerfil}")
    Call<Respuesta> listarBotonesPorPerfil(@Path("idPerfil") int idPerfil);

    @GET("api/perfil/usuario/{idUsuario}")
    Call<Respuesta> listarPerfilesPorUsuario(@Path("idUsuario") int idUsuario);
}
