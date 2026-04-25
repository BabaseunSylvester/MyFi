package com.example.myfi.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myfi.MyFiApplication
import com.example.myfi.data.MyFiRepository
import com.example.myfi.data.Profile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(private val appRepository: MyFiRepository) : ViewModel() {

    val currentLoggedInProfile: StateFlow<Profile?> = appRepository.getCurrentLoggedInProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null
        )

    fun login(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val profile = appRepository.getProfileByEmail(email).firstOrNull()
            if (profile != null) {
                if (profile.password == password) {
                    appRepository.updateProfile(profile.copy(loggedIn = true))
                    onSuccess()
                } else {
                    onError("Invalid password")
                }
            } else {
                onError("User not found")
            }
        }
    }

    fun signUp(name: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val newProfile = Profile(name = name, email = email, password = password, loggedIn = true)
            appRepository.addNewProfile(newProfile)
            onSuccess()
        }
    }

    fun logout() {
        viewModelScope.launch {
            val profile = currentLoggedInProfile.value
            if (profile != null) {
                appRepository.updateProfile(profile.copy(loggedIn = false))
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as MyFiApplication
                ProfileViewModel(application.container.repository)
            }
        }
    }
}
