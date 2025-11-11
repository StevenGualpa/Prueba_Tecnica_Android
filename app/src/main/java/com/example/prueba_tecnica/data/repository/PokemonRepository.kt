package com.example.prueba_tecnica.data.repository

import com.example.prueba_tecnica.data.api.PokeApiService
import com.example.prueba_tecnica.data.api.models.AbilityDetailResponse
import com.example.prueba_tecnica.data.api.models.AbilityListResponse
import com.example.prueba_tecnica.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PokemonRepository @Inject constructor(
    private val apiService: PokeApiService
) {
    
    fun getAbilities(limit: Int = 10, offset: Int = 0): Flow<Resource<AbilityListResponse>> = flow {
        try {
            emit(Resource.Loading())
            val response = apiService.getAbilities(limit, offset)
            
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!))
            } else {
                emit(Resource.Error<AbilityListResponse>(
                    message = "Error: ${response.code()} - ${response.message()}",
                    data = null
                ))
            }
        } catch (e: Exception) {
            emit(Resource.Error<AbilityListResponse>(
                message = e.localizedMessage ?: "Error desconocido al cargar habilidades",
                data = null
            ))
        }
    }.flowOn(Dispatchers.IO)
    
    fun getAbilityDetail(id: Int): Flow<Resource<AbilityDetailResponse>> = flow {
        try {
            emit(Resource.Loading())
            val response = apiService.getAbilityDetail(id)
            
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!))
            } else {
                emit(Resource.Error<AbilityDetailResponse>(
                    message = "Error: ${response.code()} - ${response.message()}",
                    data = null
                ))
            }
        } catch (e: Exception) {
            emit(Resource.Error<AbilityDetailResponse>(
                message = e.localizedMessage ?: "Error desconocido al cargar detalle",
                data = null
            ))
        }
    }.flowOn(Dispatchers.IO)
}

