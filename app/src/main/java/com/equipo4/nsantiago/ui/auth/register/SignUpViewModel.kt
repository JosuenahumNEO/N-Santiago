package com.equipo4.nsantiago.ui.auth.register

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.equipo4.nsantiago.R
import com.equipo4.nsantiago.data.local.SessionManager
import com.equipo4.nsantiago.data.model.RegistroTemporal
import com.equipo4.nsantiago.di.NetworkModule
import com.equipo4.nsantiago.network.AuthApi
import com.equipo4.nsantiago.network.RequestCodigoCorreo
import com.equipo4.nsantiago.network.VerifyCodigoCorreoRequest
import com.equipo4.nsantiago.network.JosueRegistroRequest
import com.equipo4.nsantiago.util.AppStrings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException

class SignUpViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val authApi: AuthApi = NetworkModule.provideRetrofit(
        NetworkModule.provideOkHttpClient(sessionManager)
    ).create(AuthApi::class.java)

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun onNombreChanged(value: String) {
        _uiState.update { it.copy(nombre = value) }
    }

    fun onPrimerApellidoChanged(value: String) {
        _uiState.update { it.copy(primerApellido = value) }
    }

    fun onTelefonoChanged(value: String) {
        _uiState.update { it.copy(telefono = value.filter { c -> c.isDigit() }.take(10)) }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword) }
    }

    fun onTermsAcceptedChanged(isAccepted: Boolean) {
        _uiState.update { it.copy(isTermsAccepted = isAccepted, showTermsError = false) }
    }

    fun onSubmitForm() {
        val state = _uiState.value
        if (!state.isTermsAccepted) {
            _uiState.update { it.copy(showTermsError = true) }
            return
        }
        if (!state.isFormValid) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, emailErrorMessage = null) }
            try {
                val correo = state.email.trim().lowercase()
                // Se guardan los datos en memoria; la cuenta se crea al confirmar el código del correo
                RegistroTemporal.correo = correo
                RegistroTemporal.contrasena = state.password
                RegistroTemporal.nombre = state.nombre.trim()
                RegistroTemporal.primerApellido = state.primerApellido.trim()
                RegistroTemporal.telefono = "+52" + state.telefono.filter { it.isDigit() }

                val response = authApi.solicitarCodigoCorreo(RequestCodigoCorreo(correo = correo))
                if (response.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, step = SignUpStep.OTP_VERIFICATION) }
                    startResendTimer()
                } else {
                    val rawError = response.errorBody()?.string()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailErrorMessage = parseError(rawError, AppStrings.get(R.string.error_unexpected))
                        )
                    }
                }
            } catch (e: IOException) {
                _uiState.update {
                    it.copy(isLoading = false, emailErrorMessage = AppStrings.get(R.string.signup_error_network))
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, emailErrorMessage = AppStrings.get(R.string.error_unexpected))
                }
            }
        }
    }

    fun onOtpDigitChanged(index: Int, digit: String) {
        val currentOtp = _uiState.value.otpCode.toMutableList()
        currentOtp[index] = digit
        _uiState.update { it.copy(otpCode = currentOtp, isOtpError = false, otpErrorMessage = null) }
    }

    fun onVerifyOtp() {
        val state = _uiState.value
        val fullCode = state.otpCode.joinToString("")
        if (fullCode.length != 6) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isOtpError = false, otpErrorMessage = null) }
            try {
                val response = authApi.verificarCodigoCorreo(
                    VerifyCodigoCorreoRequest(
                        correo = RegistroTemporal.correo.orEmpty(),
                        codigo = fullCode
                    )
                )

                if (response.isSuccessful && response.body() != null) {
                    val comprobante = response.body()!!.comprobanteCorreo
                    RegistroTemporal.comprobanteCorreo = comprobante

                    // Con el correo confirmado se crea la cuenta (sin SMS)
                    val registro = authApi.registroJosue(
                        JosueRegistroRequest(
                            correo = RegistroTemporal.correo.orEmpty(),
                            contrasena = RegistroTemporal.contrasena.orEmpty(),
                            nombre = RegistroTemporal.nombre.orEmpty(),
                            primerApellido = RegistroTemporal.primerApellido.orEmpty(),
                            segundoApellido = null,
                            telefono = RegistroTemporal.telefono.orEmpty(),
                            comprobanteCorreo = comprobante
                        )
                    )
                    val body = registro.body()
                    if (registro.isSuccessful && body != null) {
                        sessionManager.saveSession(
                            token = body.token,
                            userId = body.usuario.id,
                            nombre = body.usuario.nombre,
                            rol = body.usuario.rol,
                            correo = body.usuario.correo
                        )
                        RegistroTemporal.limpiar()
                        _uiState.update { it.copy(isLoading = false, step = SignUpStep.SUCCESS) }
                    } else {
                        val rawError = registro.errorBody()?.string()
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isOtpError = true,
                                otpErrorMessage = parseError(rawError, AppStrings.get(R.string.error_unexpected))
                            )
                        }
                    }
                } else {
                    val rawError = response.errorBody()?.string()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOtpError = true,
                            otpErrorMessage = parseError(rawError, AppStrings.get(R.string.signup_error_otp_expired))
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isOtpError = true,
                        otpErrorMessage = AppStrings.get(R.string.error_server_connection)
                    )
                }
            }
        }
    }

    fun onResendCode() {
        if (!_uiState.value.canResendCode) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val response = authApi.solicitarCodigoCorreo(
                    RequestCodigoCorreo(correo = RegistroTemporal.correo.orEmpty())
                )
                if (response.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false) }
                    startResendTimer()
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onBackToForm() {
        timerJob?.cancel()
        _uiState.update { it.copy(step = SignUpStep.FORM) }
    }

    private fun startResendTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(canResendCode = false, resendCountdown = 30) }

        timerJob = viewModelScope.launch {
            for (i in 30 downTo 1) {
                _uiState.update { it.copy(resendCountdown = i) }
                delay(1000)
            }
            _uiState.update { it.copy(canResendCode = true, resendCountdown = 0) }
        }
    }

    private fun parseError(jsonError: String?, defaultMessage: String): String {
        return try {
            val json = JSONObject(jsonError ?: "")
            json.optString("error", defaultMessage)
        } catch (e: Exception) {
            defaultMessage
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}