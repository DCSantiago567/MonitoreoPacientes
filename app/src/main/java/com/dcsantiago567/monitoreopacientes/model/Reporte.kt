package com.dcsantiago567.monitoreopacientes.model

import com.google.gson.annotations.SerializedName

/**
 * Reporte/publicación de la API REST (JSONPlaceholder /posts).
 * @SerializedName conecta los nombres en español con las claves del JSON.
 */
data class Reporte(
    @SerializedName("userId") val usuarioId: Int,
    @SerializedName("id") val id: Int? = null,
    @SerializedName("title") val titulo: String,
    @SerializedName("body") val contenido: String
)