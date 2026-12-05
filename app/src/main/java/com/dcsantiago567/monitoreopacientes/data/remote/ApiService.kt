package com.dcsantiago567.monitoreopacientes.data.remote

import com.dcsantiago567.monitoreopacientes.model.Reporte
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    /** GET: obtiene la lista remota de reportes (limitada para no cargar los 100). */
    @GET("posts")
    suspend fun obtenerReportes(@Query("_limit") limite: Int = 20): List<Reporte>

    /** POST: publica un nuevo reporte. La API devuelve el reporte creado (con id). */
    @POST("posts")
    suspend fun publicarReporte(@Body reporte: Reporte): Reporte
}