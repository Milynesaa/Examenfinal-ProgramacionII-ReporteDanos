package com.example.reportedanos.data.remote;

import com.example.reportedanos.model.Reporte;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * 🌐 Interfaz de Retrofit para definir los endpoints de la API
 * Define todas las llamadas HTTP para sincronizar reportes con el servidor
 */
public interface ApiService {

    /**
     * 📤 Enviar un nuevo reporte al servidor
     * POST /aa98f06a-785b-4d7d-9109-766a424fe1bc
     * @param reporte El reporte a enviar
     * @return Call con la respuesta del servidor
     */
    @POST("aa98f06a-785b-4d7d-9109-766a424fe1bc")
    Call<Reporte> enviarReporte(@Body Reporte reporte);

    /**
     * ✏️ Actualizar un reporte existente en el servidor
     * PUT /reportes/{id}
     * @param id ID del reporte
     * @param reporte Datos actualizados del reporte
     * @return Call con la respuesta del servidor
     */
    @PUT("reportes/{id}")
    Call<Reporte> actualizarReporte(@Path("id") int id, @Body Reporte reporte);

    /**
     * 📋 Obtener todos los reportes del servidor
     * GET /reportes
     * @return Call con la lista de reportes
     */
    @GET("reportes")
    Call<List<Reporte>> obtenerReportes();

    /**
     * 🔍 Obtener un reporte específico del servidor
     * GET /reportes/{id}
     * @param id ID del reporte
     * @return Call con el reporte solicitado
     */
    @GET("reportes/{id}")
    Call<Reporte> obtenerReporte(@Path("id") int id);

    /**
     * 📤 Sincronizar múltiples reportes
     * POST /reportes/batch
     * @param reportes Lista de reportes a sincronizar
     * @return Call con la respuesta del servidor
     */
    @POST("reportes/batch")
    Call<List<Reporte>> sincronizarReportes(@Body List<Reporte> reportes);
}