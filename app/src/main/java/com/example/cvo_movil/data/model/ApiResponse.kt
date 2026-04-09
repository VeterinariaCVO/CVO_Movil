package com.example.cvo_movil.data.model

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?
)

