package com.example.komprobapp.View.Screen

import android.Manifest
import android.content.Context
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.komprobapp.components.BottomNavigationBar
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.example.komprobapp.components.AddProblemDialog
import com.example.komprobapp.components.ProblemDetailsDialog
import com.example.komprobapp.model.Model.Problem
import com.example.komprobapp.viewmodel.ProblemViewModel
import com.example.komprobapp.R
import com.example.komprobapp.components.FiltersDialog
import com.example.komprobapp.components.SearchBar
import com.google.android.gms.maps.CameraUpdateFactory
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.example.komprobapp.ui.theme.Primary
import com.example.komprobapp.viewmodel.UserViewModel
import com.google.firebase.firestore.GeoPoint

@Composable
fun MapScreen(
    NavMain: () -> Unit,
    NavMap: () -> Unit,
    NavUserInfo: (String) -> Unit,
    currentRoute: String?,
    viewmodel: ProblemViewModel = hiltViewModel(),
    uviewmodel: UserViewModel = hiltViewModel(),
    NavBord: () -> Unit,
    NavTable:()-> Unit,
    notiProblemId: String

) {
    val context = LocalContext.current
    val showAddTeacherDialog = remember { mutableStateOf(false) }
    val showFiltersDialog = remember { mutableStateOf(false) }
    val searchText = viewmodel.searchText.collectAsState()
    val searchResults = viewmodel.searchResult.collectAsState()
    val selectedLocation = remember { mutableStateOf(LatLng(0.0, 0.0)) }
    val clickedProblem = remember { mutableStateOf<Problem?>(null) }
    val filtersState = viewmodel.filtersState.collectAsState()
    val filteredProblems = viewmodel.filteredProblems.collectAsState()
    val isThanked = viewmodel.thankedState.collectAsState()

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var currentLocation by remember { mutableStateOf<LatLng?>(null) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(43.321445, 21.896104), 15f)
    }
    var isCameraMovedManually by remember { mutableStateOf(false) }

    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    val latLng = LatLng(location.latitude, location.longitude)
                    currentLocation = latLng
                    viewmodel.updateUserLocation(latLng)

                }
            }
        }
    }
    var hasMovedToUserLocation by remember { mutableStateOf(false) }
    val notiProblem = viewmodel.notiProblem.collectAsState()
    LaunchedEffect(Unit)
    {
        if(notiProblemId!="") {
          viewmodel.getProblembyId(notiProblemId)
        }

    }
    LaunchedEffect(hasMovedToUserLocation)
    {
        clickedProblem.value=notiProblem.value

    }
    LaunchedEffect(currentLocation) {
        if (currentLocation != null && !hasMovedToUserLocation) {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(currentLocation!!, 17f ),
                durationMs = 1000
            )
            hasMovedToUserLocation = true
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startContinuousLocationUpdates(context, fusedLocationClient, locationCallback)
        }
    }

    LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    DisposableEffect(Unit) {
        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(NavMain, NavMap, NavBord,currentRoute,NavTable)
        },
        content = { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.TopCenter
            ) {


                    if (showAddTeacherDialog.value)
                        AddProblemDialog(
                            location = selectedLocation.value,
                            viewModel = viewmodel,
                            onClose = { showAddTeacherDialog.value = false }
                        )


                    if (clickedProblem.value != null) {
                        val probid = clickedProblem.value?.id
                        ProblemDetailsDialog(
                            onClose = {
                                clickedProblem.value = null
                                viewmodel.resetThankedLoadState()
                            },
                            problem = clickedProblem.value!!,
                            NavUserInfo = NavUserInfo,
                            isThanked = isThanked.value,
                            onThankedToggle = {
                                viewmodel.handleThankYou(probid!!)
                            },
                            onSolved = {
                                viewmodel.problemSolved(it)
                                viewmodel.getAllProblems()
                            },
                            isCurrentUser = uviewmodel.isCurrentUser(clickedProblem.value!!.uid),
                            viewModel = viewmodel,
                            uviewModel = uviewmodel
                        )
                    }
                    if (showFiltersDialog.value)
                        FiltersDialog(
                            onClose = { showFiltersDialog.value = false },
                            filter = filtersState.value,
                            onApplyFilters = { viewmodel.updateFilter(it) },
                        )

                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        properties = MapProperties(isMyLocationEnabled = currentLocation != null),
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = true,
                            myLocationButtonEnabled = true
                        ),
                        onMapClick = { isCameraMovedManually = true },
                        onMapLongClick = { latLng ->
                            selectedLocation.value = latLng
                            showAddTeacherDialog.value = true
                            isCameraMovedManually = true
                        }
                    ) {
                        filteredProblems.value.forEach { problem ->
                            Marker(
                                state = MarkerState(
                                    position = LatLng(
                                        problem.location.latitude,
                                        problem.location.longitude
                                    )
                                ),
                                onClick = {
                                    clickedProblem.value = problem
                                    true
                                }
                            )
                        }
                    }

                    val coroutineScope = rememberCoroutineScope()
                    val keyboardController = LocalSoftwareKeyboardController.current
                    SearchBar(
                        modifier = Modifier.align(Alignment.TopCenter),
                        searchText = searchText.value,
                        onSearchChange = { viewmodel.updateSearchText(it) },
                        onSearchClear = { viewmodel.updateSearchText("") },
                        onResultClick = { problem ->
                            viewmodel.updateSearchText("")
                            keyboardController?.hide()
                            coroutineScope.launch {
                                val loc =
                                    LatLng(problem.location.latitude, problem.location.longitude)
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newLatLngZoom(loc, 15f),
                                    durationMs = 1000
                                )


                                delay(500L)


                                clickedProblem.value = problem
                            }
                        },
                        problems = searchResults.value
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(
                                start = dimensionResource(id = R.dimen.padding_medium),
                                bottom = dimensionResource(id = R.dimen.padding_btt)
                            ),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(
                            onClick = {
                                showFiltersDialog.value = true
                            },
                            enabled = currentLocation != null
                        ) {
                            Icon(imageVector = Icons.Filled.Menu, contentDescription = "")
                        }
                        Button(
                            onClick = {
                                selectedLocation.value = currentLocation!!
                                showAddTeacherDialog.value = true
                            },
                            enabled = currentLocation != null
                        ) {
                            Icon(imageVector = Icons.Filled.Add, contentDescription = "")
                        }
                    }
                }

        }
    )
}

fun startContinuousLocationUpdates(
    context: Context,
    fusedLocationClient: FusedLocationProviderClient,
    locationCallback: LocationCallback
) {
    val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
        .setMinUpdateIntervalMillis(2000)
        .build()

    if (ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    ) {
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }
}
