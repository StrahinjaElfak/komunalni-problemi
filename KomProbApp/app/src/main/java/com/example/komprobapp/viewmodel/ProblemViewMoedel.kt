package com.example.komprobapp.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.komprobapp.model.Model.User
import com.example.komprobapp.model.Repository.ProblemRepository
import com.example.komprobapp.model.Repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import  com.example.komprobapp.model.Model.Problem
import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.launch
import android.R.id.message
import android.util.Log
import android.util.Log.e
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.komprobapp.model.Model.Filter
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.Timestamp
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.stateIn
import java.util.Date
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.onFailure

@HiltViewModel
class ProblemViewModel@Inject constructor(private val repo: ProblemRepository ): ViewModel() {

    private val _problemState : MutableStateFlow<ObjectState>
            = MutableStateFlow(ObjectState.Idle)
    val problemState: StateFlow<ObjectState> = _problemState.asStateFlow()


    private val _allProblems : MutableStateFlow<List<Problem>>
            = MutableStateFlow(emptyList())
    val allProblems: StateFlow<List<Problem>> = _allProblems.asStateFlow()

    private val _searchText : MutableStateFlow<String>
            = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()



    private val _userLocation = MutableStateFlow<LatLng?>(null)
    val userLocation = _userLocation.asStateFlow()


    fun updateUserLocation(location: LatLng) {
        _userLocation.value = location
    }


    init {
        getAllProblems()
    }

    private val _isMarkerSaved = MutableStateFlow(false)
    val isMarkerSaved: StateFlow<Boolean> = _isMarkerSaved.asStateFlow()


    fun resetMarkerSaved() {
        _isMarkerSaved.value = false
    }

    fun addProblem(
        title: String,
        description: String,
        category: String,
        location: LatLng
    ) {
        _problemState.value = com.example.komprobapp.viewmodel.ObjectState.Loading
        viewModelScope.launch {
            val result =repo.addProblem(title,  description, category, location)
                result.onSuccess {
                    _isMarkerSaved.value = true
                    getAllProblems()
                    _problemState.value = com.example.komprobapp.viewmodel.ObjectState.Success
                }.onFailure { e ->
                    _problemState.value = com.example.komprobapp.viewmodel.ObjectState.Error(e.message ?: "Failed to add object")
                }
            }
        }
    fun getAllProblems(
    ) {
        _problemState.value = com.example.komprobapp.viewmodel.ObjectState.Loading
        viewModelScope.launch {
            val result = repo.getAllProblems()
            result.onSuccess { problems->
                _allProblems.value = problems
                _problemState.value = com.example.komprobapp.viewmodel.ObjectState.Success

                Log.d("Svi objekti nakon fetcha", "${problems}")
            }.onFailure { e ->
                _problemState.value = com.example.komprobapp.viewmodel.ObjectState.Error(
                    e.message ?: "Failed to fetch objects"
                )
            }
        }
    }


    private val _filtersState = MutableStateFlow(Filter())
    val filtersState = _filtersState.asStateFlow()



    val filteredProblems = combine(filtersState, allProblems, userLocation) { filters, problems, location ->
        problems.filter { problem ->
            if (problem.solved==true) {
                return@filter false
            }
            // Kategorija
            if (filters.category.isNotEmpty() && filters.category != "All") {
                if (problem.category != filters.category) return@filter false
            }

            // Lokacija
            if (location != null) {
                val distance = calculateDistance(
                    location.latitude,
                    location.longitude,
                    problem.location.latitude,
                    problem.location.longitude
                )
                if (distance > filters.distance) return@filter false
            }

            // Datum
            if (filters.startDate != null && filters.endDate != null) {
                val timestamp = problem.date.toDate().time
                if (timestamp < filters.startDate!! || timestamp > filters.endDate!!) {
                    return@filter false
                }
            }

            true // Ako je sve prošlo
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    fun updateFilter(newState: Filter) {
        _filtersState.value = newState
    }

    @OptIn(FlowPreview::class)
    val searchResult = searchText
        .debounce(500L)
        .combine(filteredProblems) { text, problemList ->
            if (text.isBlank()) {
                emptyList()
            } else {
                problemList.filter {
                    it.doesMatchSearchQuery(text)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchText(text: String) {
        _searchText.value = text
    }



    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371000.0

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadius * c
    }

    private val _isThankedLoaded = MutableStateFlow(false)
    val isThankedLoaded: StateFlow<Boolean> = _isThankedLoaded.asStateFlow()

    private val _thankedState : MutableStateFlow<Boolean>
            = MutableStateFlow(false)
    val thankedState: StateFlow<Boolean> = _thankedState.asStateFlow()

     fun handleThankYou(problemId: String)
    {
        viewModelScope.launch {
          repo.handleThankYou(problemId)
         _isThankedLoaded.value = true

        }
        _thankedState.value = true
    }



     fun hasUserThanked(problemId: String) {

         viewModelScope.launch {
             val result= repo.hasUserThanked(problemId)
             _thankedState.value = result
             _isThankedLoaded.value = true
         }

    }

    fun resetThankedLoadState() {
        _isThankedLoaded.value = false
    }

    fun problemSolved(problemId: String) {

        viewModelScope.launch {
             repo.problemSolved(problemId)

        }

    }
    private val _notiProblem : MutableStateFlow<Problem?>
            = MutableStateFlow(null)
    val notiProblem: StateFlow<Problem?> = _notiProblem.asStateFlow()

    fun getProblembyId(pid: String){

        repo.getProblemById (pid) { problem ->
            _notiProblem.value = problem
        }

    }


}


sealed class ObjectState {
    object Idle : ObjectState()
    object Loading : ObjectState()
    object Success : ObjectState()
    data class ObjectsFetched(val objects: List<Problem>) : ObjectState()
    data class Error(val message: String) : ObjectState()
}