package com.example.cvo_movil.data.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role_id: Int,
    val role: String?,
    val phone: String?,
    val address: String?,
    val active: Boolean,
    val gender: String?,
    val birth_date: String?,
    val age: Int?,
    val profile_photo: String?,
    val created_at: String?,

)