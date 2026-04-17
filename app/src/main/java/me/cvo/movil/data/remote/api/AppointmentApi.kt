package me.cvo.movil.data.remote.api

import me.cvo.movil.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface AppointmentApi {

    @GET("appointments")
    suspend fun getMyAppointments(): Response<ApiResponseDto<List<AppointmentDto>>>

    // Cliente usa /cliente/appointments
    @POST("cliente/appointments")
    suspend fun createAppointment(
        @Body body: CreateAppointmentRequest
    ): Response<ApiResponseDto<AppointmentDto>>

    @GET("services")
    suspend fun getServices(): Response<ApiResponseDto<List<ServiceDto>>>

    // /working-days?month=X&year=Y
    @GET("working-days")
    suspend fun getWorkingDays(
        @Query("month") month: Int,
        @Query("year") year: Int
    ): Response<List<WorkingDayDto>>

    // /admin/working-days/{id}/time-slots  →  para cliente usar working-days/{id}
    @GET("working-days/{dayId}/time-slots")
    suspend fun getTimeSlotsForDay(
        @Path("dayId") dayId: Int
    ): Response<ApiResponseDto<List<TimeSlotDto>>>
}