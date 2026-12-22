package com.gas.questify.viewmodel

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.R
import com.gas.questify.modeldata.DetailLogin
import com.gas.questify.modeldata.LoginData
import com.gas.questify.modeldata.UIStateLogin
import com.gas.questify.repositori.RepositoryAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StatusUiLogin {
    data object Idle : StatusUiLogin
    data object Loading : StatusUiLogin
    data class Success(val loginData: LoginData) : StatusUiLogin
    data class Error(val message: String) : StatusUiLogin
}

data class LoginFormState(
    val uiStateLogin: UIStateLogin = UIStateLogin(),
    @StringRes val emailErrorRes: Int? = null,
    @StringRes val passwordErrorRes: Int? = null
)

class LoginViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    private val _formState = MutableStateFlow(LoginFormState())
    val formState: StateFlow<LoginFormState> = _formState.asStateFlow()

    private val _statusUiLogin = MutableStateFlow<StatusUiLogin>(StatusUiLogin.Idle)
    val statusUiLogin: StateFlow<StatusUiLogin> = _statusUiLogin.asStateFlow()

    fun updateEmail(email: String) {
        _formState.update { current ->
            val updatedDetail = current.uiStateLogin.detailLogin.copy(email = email)
            val emailError = validateEmail(email)
            current.copy(
                uiStateLogin = UIStateLogin(
                    detailLogin = updatedDetail,
                    isEntryValid = isFormValid(updatedDetail)
                ),
                emailErrorRes = emailError
            )
        }
        resetErrorIfNeeded()
    }

    fun updatePassword(password: String) {
        _formState.update { current ->
            val updatedDetail = current.uiStateLogin.detailLogin.copy(password = password)
            val passwordError = validatePassword(password)
            current.copy(
                uiStateLogin = UIStateLogin(
                    detailLogin = updatedDetail,
                    isEntryValid = isFormValid(updatedDetail)
                ),
                passwordErrorRes = passwordError
            )
        }
        resetErrorIfNeeded()
    }

    fun login() {
        val currentDetail = _formState.value.uiStateLogin.detailLogin
        val emailError = validateEmail(currentDetail.email)
        val passwordError = validatePassword(currentDetail.password)

        if (emailError != null || passwordError != null) {
            _formState.update {
                it.copy(
                    emailErrorRes = emailError,
                    passwordErrorRes = passwordError,
                    uiStateLogin = it.uiStateLogin.copy(isEntryValid = false)
                )
            }
            return
        }

        if (_statusUiLogin.value is StatusUiLogin.Loading) return

        viewModelScope.launch {
            _statusUiLogin.value = StatusUiLogin.Loading
            try {
                val result = repositoryAuth.login(
                    email = currentDetail.email,
                    password = currentDetail.password
                )
                _statusUiLogin.value = StatusUiLogin.Success(result)
            } catch (e: Exception) {
                _statusUiLogin.value = StatusUiLogin.Error(
                    e.message ?: "Login gagal. Silakan periksa kembali kredensial Anda."
                )
            }
        }
    }

    private fun resetErrorIfNeeded() {
        if (_statusUiLogin.value is StatusUiLogin.Error) {
            _statusUiLogin.value = StatusUiLogin.Idle
        }
    }

    @StringRes
    private fun validateEmail(email: String): Int? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> R.string.error_email_empty
            !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches() -> R.string.error_email_invalid
            else -> null
        }
    }

    @StringRes
    private fun validatePassword(password: String): Int? =
        if (password.isEmpty()) R.string.error_password_empty else null

    private fun isFormValid(detail: DetailLogin): Boolean =
        validateEmail(detail.email) == null && validatePassword(detail.password) == null
}