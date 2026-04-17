package me.cvo.movil.ui.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import me.cvo.movil.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val passwordConfirmation: String = "",
    val phone: String = "",
    val address: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(name = value, error = null)
    }

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, error = null)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, error = null)
    }

    fun onPasswordConfirmationChange(value: String) {
        _uiState.value = _uiState.value.copy(passwordConfirmation = value, error = null)
    }

    fun onPhoneChange(value: String) {
        _uiState.value = _uiState.value.copy(phone = value, error = null)
    }

    fun onAddressChange(value: String) {
        _uiState.value = _uiState.value.copy(address = value, error = null)
    }

    fun register() {
        val state = _uiState.value

        when {
            state.name.trim().length < 3 -> {
                _uiState.value = state.copy(error = "El nombre debe tener al menos 3 caracteres")
                return
            }
            state.email.trim().isBlank() -> {
                _uiState.value = state.copy(error = "El correo es obligatorio")
                return
            }
            state.password.length < 6 -> {
                _uiState.value = state.copy(error = "La contraseña debe tener mínimo 6 caracteres")
                return
            }
            state.password != state.passwordConfirmation -> {
                _uiState.value = state.copy(error = "Las contraseñas no coinciden")
                return
            }
            state.phone.trim().length < 10 -> {
                _uiState.value = state.copy(error = "El teléfono debe tener al menos 10 dígitos")
                return
            }
            state.address.trim().length < 4 -> {
                _uiState.value = state.copy(error = "La dirección es obligatoria")
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = state.copy(
                isLoading = true,
                error = null,
                successMessage = null
            )

            authRepository.register(
                name = state.name.trim(),
                email = state.email.trim(),
                password = state.password,
                passwordConfirmation = state.passwordConfirmation,
                phone = state.phone.trim(),
                address = state.address.trim()
            ).onSuccess { message ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = message
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Ocurrió un error"
                )
            }
        }
    }

    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
}