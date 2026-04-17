package me.cvo.movil.data.repository

import android.util.Log
import me.cvo.movil.data.remote.api.PetApi
import me.cvo.movil.data.remote.dto.PetDto
import me.cvo.movil.data.remote.dto.PetRequest

class PetRepository(private val api: PetApi) {

    suspend fun getPets(): List<PetDto> {
        return try {
            val response = api.getPets()
            if (!response.isSuccessful) {
                val error = response.errorBody()?.string()
                Log.e("PetRepository", "getPets HTTP ${response.code()}: $error")
                return emptyList()
            }
            response.body()?.data ?: emptyList()
        } catch (e: Exception) {
            Log.e("PetRepository", "getPets excepción: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun createPet(body: PetRequest): Boolean {
        return try {
            val response = api.createPet(body)
            if (!response.isSuccessful) {
                val error = response.errorBody()?.string()
                Log.e("PetRepository", "createPet HTTP ${response.code()}: $error")
            }
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("PetRepository", "createPet excepción: ${e.message}", e)
            false
        }
    }
}