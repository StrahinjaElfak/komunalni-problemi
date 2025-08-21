package com.example.komprobapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.example.komprobapp.Screens
import com.example.komprobapp.model.Repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel@Inject constructor(private val repo: UserRepository ): ViewModel() {
    private val _loginState : MutableStateFlow<RegistrationState>
            = MutableStateFlow(RegistrationState.Idle)
    val loginState: StateFlow<RegistrationState> = _loginState.asStateFlow()

    fun loginUser(email: String, password: String) {
        _loginState.value = com.example.komprobapp.viewmodel.RegistrationState.Loading

        repo.loginUser(email, password) { success, message ->
                _loginState.value = if (success) {
                    com.example.komprobapp.viewmodel.RegistrationState.Success
                } else {
                    com.example.komprobapp.viewmodel.RegistrationState.Error("Invalid email or password. Please try again.")
                }
            }

    }

    fun logout() {
        repo.logout()
        _loginState.value = com.example.komprobapp.viewmodel.RegistrationState.Idle  // Resetovanje stanja

    }


}
