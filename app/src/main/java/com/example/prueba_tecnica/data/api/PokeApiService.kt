package com.example.prueba_tecnica.data.api

import com.example.prueba_tecnica.data.api.models.AbilityDetailResponse
import com.example.prueba_tecnica.data.api.models.AbilityListResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Servicio de Retrofit para consumir la API de PokéAPI
 */
interface PokeApiService {
    
    /**
     * Obtiene una lista paginada de habilidades
     * @param limit Número de elementos a obtener (default: 10)
     * @param offset Offset para paginación (default: 0)
     * @return Lista de habilidades con información de paginación
     */
    @GET("ability")
    suspend fun getAbilities(
        @Query("limit") limit: Int = 10,
        @Query("offset") offset: Int = 0
    ): Response<AbilityListResponse>
    
    /**
     * Obtiene el detalle completo de una habilidad
     * @param id ID de la habilidad
     * @return Detalle completo de la habilidad
     */
    @GET("ability/{id}")
    suspend fun getAbilityDetail(
        @Path("id") id: Int
    ): Response<AbilityDetailResponse>
}

