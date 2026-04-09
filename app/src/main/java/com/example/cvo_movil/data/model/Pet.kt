package com.example.cvo_movil.data.model


data class Pet(
    val id: Int,
    val name: String,
    val species: String,
    val breed: String?,
    val color: String?,
    val special_marks: String?,
    val weight: Double?,
    val sex: String,
    val age: Int?,
    val photo_url: String?,
    val owner_id: Int,
    val owner: PetOwner?,
    val active: Boolean,
    val created_at: String?)


data class PetOwner(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String?
)