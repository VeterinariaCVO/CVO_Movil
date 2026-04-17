package me.cvo.movil.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiResponseDto<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val errors: Any? = null
)

data class LoginRequestDto(val email: String, val password: String)

data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String,   // ← camelCase in Kotlin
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

// ── MASCOTAS ──────────────────────────────────────────────

data class PetDto(
    val id: Int,
    val name: String,
    val species: String,
    val breed: String?,
    val color: String?,
    val sex: String,
    val age: Int?,
    val weight: Double?,
    @SerializedName("special_marks") val specialMarks: String?,
    @SerializedName("photo_path")    val photoPath: String?,
    val active: Boolean
)

// sex tiene default "male" para que el formulario no lo requiera explícitamente
data class PetRequest(
    val name: String,
    val species: String,
    val breed: String? = null,
    val color: String? = null,
    val sex: String = "male",
    val age: Int? = null,
    val weight: Double? = null,
    @SerializedName("special_marks") val specialMarks: String? = null
)

// ── CITAS ─────────────────────────────────────────────────

data class AppointmentDto(
    val id: Int,
    val status: String,
    val notes: String?,
    @SerializedName("is_walk_in") val isWalkIn: Boolean,
    val pet: PetDto?,
    val service: ServiceDto?,
    @SerializedName("time_slot") val timeSlot: TimeSlotDto?
)

data class ServiceDto(
    val id: Int,
    val name: String,
    val description: String?,
    val price: Double?
)

data class TimeSlotDto(
    val id: Int,
    @SerializedName("start_time")   val startTime: String,
    @SerializedName("end_time")     val endTime: String,
    val status: String,
    @SerializedName("is_open")      val isOpen: Boolean = true,
    @SerializedName("working_day")  val workingDay: WorkingDayDto?
)

data class WorkingDayDto(
    val id: Int,
    val date: String,
    @SerializedName("is_open") val isOpen: Boolean,
    @SerializedName("time_slots") val timeSlots: List<TimeSlotDto>? = null  // ← agrega esto
)

data class CreateAppointmentRequest(
    @SerializedName("pet_id")       val petId: Int,
    @SerializedName("time_slot_id") val timeSlotId: Int,
    @SerializedName("service_id")   val serviceId: Int,
    val notes: String? = null
)