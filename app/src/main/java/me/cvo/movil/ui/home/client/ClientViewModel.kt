package me.cvo.movil.ui.home.client

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import me.cvo.movil.data.local.SessionManager
import me.cvo.movil.data.remote.dto.*
import me.cvo.movil.data.repository.AppointmentRepository
import me.cvo.movil.data.repository.PetRepository

class ClientViewModel(
    private val appointmentRepository: AppointmentRepository,
    private val petRepository: PetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _userName       = mutableStateOf("Usuario")
    val userName: State<String> = _userName

    private val _pets                    = mutableStateOf<List<PetDto>>(emptyList())
    val pets: State<List<PetDto>>        = _pets

    private val _appointments                        = mutableStateOf<List<AppointmentDto>>(emptyList())
    val appointments: State<List<AppointmentDto>>    = _appointments

    private val _services                        = mutableStateOf<List<ServiceDto>>(emptyList())
    val services: State<List<ServiceDto>>        = _services

    private val _workingDays                         = mutableStateOf<List<WorkingDayDto>>(emptyList())
    val workingDays: State<List<WorkingDayDto>>       = _workingDays

    private val _availableSlots                      = mutableStateOf<List<TimeSlotDto>>(emptyList())
    val availableSlots: State<List<TimeSlotDto>>      = _availableSlots

    private val _isLoading               = mutableStateOf(false)
    val isLoading: State<Boolean>        = _isLoading

    private val _errorMessage            = mutableStateOf<String?>(null)
    val errorMessage: State<String?>     = _errorMessage

    init { loadAllData() }

    fun loadAllData() {
        viewModelScope.launch {
            _isLoading.value  = true
            _errorMessage.value = null
            try {
                sessionManager.getUserName()?.let { _userName.value = it }

                _pets.value = petRepository.getPets()

                appointmentRepository.getMyAppointments()
                    .onSuccess  { _appointments.value = it }
                    .onFailure  {
                        Log.e("ClientVM", "Citas: ${it.message}")
                        _errorMessage.value = "No se pudieron cargar las citas"
                    }
            } catch (e: Exception) {
                Log.e("ClientVM", "Error general: ${e.message}", e)
                _errorMessage.value = "Error de conexión: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadServices() {
        viewModelScope.launch {
            appointmentRepository.getServices()
                .onSuccess { _services.value = it }
                .onFailure { Log.e("ClientVM", "Servicios: ${it.message}") }
        }
    }

    fun loadWorkingDays(month: Int, year: Int) {
        viewModelScope.launch {
            appointmentRepository.getWorkingDays(month, year)
                .onSuccess {
                    Log.d("ClientVM", "WorkingDays recibidos: ${it.size}")
                    _workingDays.value = it.filter { d -> d.isOpen }
                }
                .onFailure {
                    Log.e("ClientVM", "WorkingDays error: ${it.message}")
                }
        }
    }

    fun loadSlotsForDay(dayId: Int) {
        viewModelScope.launch {
            _availableSlots.value = emptyList()
            appointmentRepository.getAvailableSlots(dayId)
                .onSuccess { _availableSlots.value = it }
                .onFailure { Log.e("ClientVM", "Slots: ${it.message}") }
        }
    }

    fun createPet(
        name: String,
        species: String,
        sex: String,
        breed: String?,
        age: Int?,
        weight: Double?,
        color: String?,
        specialMarks: String?,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val ok = petRepository.createPet(
                    PetRequest(
                        name         = name,
                        species      = species,
                        sex          = sex,
                        breed        = breed,
                        age          = age,
                        weight       = weight,
                        color        = color,
                        specialMarks = specialMarks
                    )
                )
                if (ok) {
                    loadAllData()
                    onResult(true, "Mascota registrada correctamente")
                } else {
                    onResult(false, "No se pudo registrar la mascota")
                }
            } catch (e: Exception) {
                onResult(false, "Error: ${e.message}")
            }
        }
    }

    fun createAppointment(
        petId: Int,
        slotId: Int,
        serviceId: Int,
        notes: String?,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            appointmentRepository.createAppointment(petId, slotId, serviceId, notes)
                .onSuccess { loadAllData(); onResult(true, "Cita agendada correctamente") }
                .onFailure { onResult(false, "Error al agendar: ${it.message}") }
        }
    }
}