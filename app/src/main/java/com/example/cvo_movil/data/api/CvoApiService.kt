package com.example.cvo_movil.data.api

import com.example.cvo_movil.data.model.ApiResponse
import com.example.cvo_movil.data.model.Pet
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface CvoApiService {





//rutas de mis mascotas
    @GET("mis-mascotas")
    suspend fun getMisMascotas(): Response<ApiResponse<List<Pet>>>

    @GET("mis-mascotas/{id}")
    suspend fun getMiMascota(@Path("id") id: Int): Response<ApiResponse<Pet>>


}