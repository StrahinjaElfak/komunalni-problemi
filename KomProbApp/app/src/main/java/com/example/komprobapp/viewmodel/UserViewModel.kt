package com.example.komprobapp.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.komprobapp.model.Model.Problem
import com.example.komprobapp.model.Model.User
import com.example.komprobapp.model.Repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class UserViewModel@Inject constructor(private val repo: UserRepository ): ViewModel() {

    private val _userState : MutableStateFlow<UserState>
            = MutableStateFlow(UserState.Idle)
    val userState: StateFlow<UserState> = _userState.asStateFlow()

    private val _currentUser : MutableStateFlow<User?>
            = MutableStateFlow(User())
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _allUsers : MutableStateFlow<List<User>>
            = MutableStateFlow(emptyList())
    val allUsers: StateFlow<List<User>> = _allUsers.asStateFlow()

    private val _thankedUsers : MutableStateFlow<List<User>>
            = MutableStateFlow(emptyList())
    val thankedUsers: StateFlow<List<User>> = _thankedUsers.asStateFlow()


    private val _isThankedLoaded = MutableStateFlow(false)
    val isThankedLoaded: StateFlow<Boolean> = _isThankedLoaded.asStateFlow()

    fun getCurrentUser() {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        if (currentUserId != null) {
            repo.getUserById(currentUserId) { user ->

                _currentUser.value = user
            }
        }
    }

    fun getUserbyId(uid: String) {

            repo.getUserById(uid) { user ->
                _currentUser.value = user
            }

    }
    fun isCurrentUser(uid:String): Boolean
    {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        if(currentUserId==uid) {
         return true
        }
        else{
            return false
        }

    }
    fun getAllUsers() {

        viewModelScope.launch {
            val res=repo.getAllUsers()
            _userState.value = UserState.Loading
            res.onSuccess { problems->
                _allUsers.value = problems
                _userState.value= UserState.Fetched
            }

        }

    }
    fun getThankedUsers(problemId: String) {

        viewModelScope.launch {
            val res=repo.getThankedUsers(problemId)
            res.onSuccess { users->
                _thankedUsers.value=users
                _isThankedLoaded.value = true
            }

        }

    }
    fun resetThankedLoadState() {
        _isThankedLoaded.value = false
    }


}

sealed class UserState {
    object Idle : UserState()
    object Loading : UserState()
    object Fetched : UserState()
    data class Error(val message: String) : UserState()
}
