package com.gas.questify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.repositori.RepositoryAuth
import com.gas.questify.repositori.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StatusSesi {
    data object Loading : StatusSesi
    data object LoggedOut : StatusSesi
    data class LoggedIn(val session: UserSession) : StatusSesi
}

class SessionViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    val statusSesi: StateFlow<StatusSesi> = repositoryAuth.sessionFlow
        .map { session ->
            if (session.isLoggedIn) StatusSesi.LoggedIn(session) else StatusSesi.LoggedOut
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = StatusSesi.Loading
        )

    private val _isLoggingOut = MutableStateFlow(false)
    val isLoggingOut: StateFlow<Boolean> = _isLoggingOut.asStateFlow()

    fun logout() {
        if (_isLoggingOut.value) return
        viewModelScope.launch {
            _isLoggingOut.value = true
            try {
                repositoryAuth.logout()
            } finally {
                _isLoggingOut.value = false
            }
        }
    }
}