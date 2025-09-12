package com.example.login.expediente_medico.servicio;

import com.example.login.expediente_medico.data.Organizacion;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface OrganizacionServicio {
    // Ejemplo: Obtener todas las organizaciones
    @GET("organizaciones")
    Call<List<Organizacion>> obtenerOrganizaciones();

    // Ejemplo: Registrar una organización (envía un objeto y espera respuesta del servidor)
    @POST("organizaciones")
    Call<Void> registrarOrganizacion(@Body Organizacion organizacion);


    // Si quieres buscar por correo (ejemplo: /organizaciones/buscar?correo=ejemplo@correo.com)
    @GET("organizaciones/buscar")
    Call<Organizacion> buscarPorCorreo(@Query("correo") String correo);
}
