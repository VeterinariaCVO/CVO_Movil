package me.cvo.movil.data.remote.dto

data class ApiResponseDto<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val errors: Any? = null
)

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
    val password_confirmation: String,
    val phone: String,
    val address: String
)

data class UserDto(
    val id: Int,
    val name: String,
    val email: String,
    val role_id: Int,
    val role: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val active: Boolean
)

data class LoginDataDto(
    val user: UserDto,
    val role: Int,
    val token: String
)