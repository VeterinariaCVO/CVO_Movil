package me.cvo.movil.data.repository

import android.util.Log
import me.cvo.movil.data.remote.api.AppointmentApi
import me.cvo.movil.data.remote.dto.*

class AppointmentRepository(private val api: AppointmentApi) {

    suspend fun getWorkingDays(month: Int, year: Int): Result<List<WorkingDayDto>> = runCatching {
        val response = api.getWorkingDays(month, year)
        if (!response.isSuccessful) throw Exception("Error HTTP ${response.code()}")
        (response.body() ?: emptyList()).filter { it.isOpen }
    }

    suspend fun getAvailableSlots(dayId: Int): Result<List<TimeSlotDto>> = runCatching {
        val response = api.getTimeSlotsForDay(dayId)
        if (!response.isSuccessful) {
            val error = response.errorBody()?.string()
            Log.e("AppointmentRepo", "getTimeSlotsForDay HTTP ${response.code()}: $error")
            throw Exception("Error HTTP ${response.code()}")
        }
        (response.body()?.data ?: emptyList()).filter { it.isOpen }
    }

    suspend fun getServices(): Result<List<ServiceDto>> = runCatching {
        val response = api.getServices()
        if (!response.isSuccessful) {
            val error = response.errorBody()?.string()
            Log.e("AppointmentRepo", "getServices HTTP ${response.code()}: $error")
            throw Exception("Error HTTP ${response.code()}")
        }
        response.body()?.data ?: emptyList()
    }

    suspend fun createAppointment(
        petId: Int,
        slotId: Int,
        serviceId: Int,
        notes: String?
    ): Result<AppointmentDto> = runCatching {
        val request = CreateAppointmentRequest(petId, slotId, serviceId, notes)
        val response = api.createAppointment(request)
        if (!response.isSuccessful) {
            val error = response.errorBody()?.string()
            Log.e("AppointmentRepo", "createAppointment HTTP ${response.code()}: $error")
            throw Exception("Error HTTP ${response.code()}: $error")
        }
        response.body()?.data ?: throw Exception("Respuesta vacía del servidor")
    }

    suspend fun getMyAppointments(): Result<List<AppointmentDto>> = runCatching {
        val response = api.getMyAppointments()
        if (!response.isSuccessful) {
            val error = response.errorBody()?.string()
            Log.e("AppointmentRepo", "getMyAppointments HTTP ${response.code()}: $error")
            throw Exception("Error HTTP ${response.code()}")
        }
        response.body()?.data ?: emptyList()
    }
}