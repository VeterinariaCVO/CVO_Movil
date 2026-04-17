package me.cvo.movil.data.repository

import me.cvo.movil.data.local.SessionManager
import me.cvo.movil.data.remote.api.AuthApi
import me.cvo.movil.data.remote.dto.LoginDataDto
import me.cvo.movil.data.remote.dto.LoginRequestDto
import me.cvo.movil.data.remote.dto.RegisterRequestDto

class AuthRepository(
    private val authApi: AuthApi,
    private val sessionManager: SessionManager
) {

    suspend fun login(email: String, password: String): Result<LoginDataDto> {
        return try {
            val response = authApi.login(LoginRequestDto(email, password))
            val body = response.body()

            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(body?.message ?: "No se pudo iniciar sesión"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red: ${e.message}"))
        }
    }

    suspend fun register(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
        phone: String,
        address: String
    ): Result<String> {
        return try {
            val response = authApi.register(
                RegisterRequestDto(
                    name = name,
                    email = email,
                    password = password,
                    // SOLUCIÓN: Usamos el nombre de parámetro correcto del DTO
                    passwordConfirmation = passwordConfirmation,
                    phone = phone,
                    address = address
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                // El operador ?: asegura que siempre devuelvas un String, cumpliendo con Result<String>
                Result.success(body.message ?: "Registro completado con éxito")
            } else {
                Result.failure(Exception(body?.message ?: "Error en el registro"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveSession(data: LoginDataDto) {
        sessionManager.saveSession(
            token = data.token,
            roleId = data.user.role_id,
            userName = data.user.name,
            userEmail = data.user.email
        )
    }

    suspend fun getSavedToken(): String? = sessionManager.getToken()

    suspend fun getSavedRoleId(): Int? = sessionManager.getRoleId()

    suspend fun logout() {
        try {
            authApi.logout()
        } catch (_: Exception) {
        } finally {
            sessionManager.clearSession()
        }
    }

    suspend fun clearSession() {
        sessionManager.clearSession()
    }

    suspend fun getUserName(): String? = sessionManager.getUserName()
}