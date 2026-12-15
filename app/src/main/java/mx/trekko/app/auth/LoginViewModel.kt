package mx.trekko.app.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.trekko.app.common.AppError
import mx.trekko.app.common.Validators
import mx.trekko.app.data.repository.AuthRepository

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChange(value: String) {
        _state.update {
            it.copy(email = value, emailError = null, generalError = null)
        }
    }

    fun onPasswordChange(value: String) {
        _state.update {
            it.copy(password = value, passwordError = null, generalError = null)
        }
    }

    fun submit() {
        val current = _state.value
        if (current.isLoading) return

        val emailError = if (!Validators.isValidEmail(current.email)) {
            "Ingresa un correo válido."
        } else {
            null
        }
        val passwordError = if (!Validators.isValidPassword(current.password)) {
            "La contraseña debe tener al menos 6 caracteres."
        } else {
            null
        }

        if (emailError != null || passwordError != null) {
            _state.update {
                it.copy(emailError = emailError, passwordError = passwordError)
            }
            return
        }

        _state.update { it.copy(isLoading = true, generalError = null) }

        viewModelScope.launch {
            val result = authRepository.signIn(current.email, current.password)
            if (result.isSuccess) {
                _state.update { it.copy(isLoading = false) }
            } else {
                val message = (result.exceptionOrNull() as? AppError)?.message
                    ?: "Ocurrió un error. Intenta de nuevo."
                _state.update {
                    it.copy(isLoading = false, generalError = message)
                }
            }
        }
    }
}
