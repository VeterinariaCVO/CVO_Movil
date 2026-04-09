package com.example.cvo_movil.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val URL_BASE = "http://137.184.92.182/api/"

    // Token que se guarda después del login
    var tokenActual: String? = null

    private val clienteHttp: OkHttpClient by lazy {


        // aqui agrega el token en cada petición automáticamente es como el beforeFetch de ApiUseFetch en Vue
        val interceptorDeToken = okhttp3.Interceptor { cadena ->
            val peticion = cadena.request().newBuilder()
                .addHeader("Accept", "application/json")
                .apply {
                    if (tokenActual != null) {
                        addHeader("Authorization", "Bearer $tokenActual")
                    }
                }
                .build()
            cadena.proceed(peticion)
        }



    // Instancia de la API lista para usar practicamente es el const ApiUseFetch = createFetch({
    val api: CvoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CvoApiService::class.java)
    }
}
