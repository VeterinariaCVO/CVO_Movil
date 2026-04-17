package me.cvo.movil.data.remote.api

import me.cvo.movil.data.remote.dto.ApiResponseDto
import me.cvo.movil.data.remote.dto.LoginDataDto
import me.cvo.movil.data.remote.dto.LoginRequestDto
import me.cvo.movil.data.remote.dto.RegisterRequestDto
import me.cvo.movil.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {

    @POST("login")
    suspend fun login(
        @Body body: LoginRequestDto
    ): Response<ApiResponseDto<LoginDataDto>>

    @POST("register")
    suspend fun register(
        @Body body: RegisterRequestDto
    ): Response<ApiResponseDto<UserDto>>

    @POST("logout")
    suspend fun logout(): Response<ApiResponseDto<Any>>

    @GET("me")
    suspend fun me(): Response<ApiResponseDto<UserDto>>

}