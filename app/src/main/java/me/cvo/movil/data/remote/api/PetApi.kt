package me.cvo.movil.data.remote.api

import me.cvo.movil.data.remote.dto.ApiResponseDto
import me.cvo.movil.data.remote.dto.PetDto
import me.cvo.movil.data.remote.dto.PetRequest
import retrofit2.Response
import retrofit2.http.*

interface PetApi {

    @GET("mis-mascotas")
    suspend fun getPets(): Response<ApiResponseDto<List<PetDto>>>

    @POST("mis-mascotas")
    suspend fun createPet(
        @Body body: PetRequest
    ): Response<ApiResponseDto<PetDto>>
}