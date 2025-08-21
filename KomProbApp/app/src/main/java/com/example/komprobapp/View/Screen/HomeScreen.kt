package com.example.komprobapp.View.Screen

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.komprobapp.viewmodel.LoginViewModel
import com.example.komprobapp.viewmodel.UserViewModel
import com.example.komprobapp.R
import com.example.komprobapp.model.Model.User
import com.example.komprobapp.components.BottomNavigationBar
import android.content.Intent
import com.example.komprobapp.services.LocationService
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.komprobapp.components.loadServiceState
import com.example.komprobapp.components.saveServiceState
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userViewModel: UserViewModel = hiltViewModel(),
    loginViewModel: LoginViewModel = hiltViewModel(),
    onLogoutClicked: () -> Unit,
    NavMain: () -> Unit,
    NavMap: () -> Unit,
    currentRoute: String?,
    NavUserDetails: (String) -> Unit,
    NavBord: () -> Unit,
    NavTable:()-> Unit

) {
    val context = LocalContext.current


    userViewModel.getCurrentUser()
    val currentUserState = userViewModel.currentUser.collectAsState()
    val currentUser = currentUserState.value
    if (currentUser == User()) {
        // Prikaži samo loading kružić dok nema korisnika
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        // Kada je korisnik učitan, prikaži glavni sadržaj
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = {
                            NavUserDetails(currentUser!!.uid)
                        }) {
                            Icon(
                                painter = painterResource(id = R.drawable.profile),
                                contentDescription = "User Profile",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = currentUser!!.username,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    },
                    actions = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Logout", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = {
                                loginViewModel.logout()
                                onLogoutClicked()
                            }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.logout),
                                    contentDescription = "Logout",
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                BottomNavigationBar(NavMain, NavMap, NavBord,currentRoute,NavTable)
            },
            content = { paddingValues ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .background(Color.White)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.slika),
                        contentDescription = "School Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .height(290.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Welcome to the app for reporting community issues!",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "This app allows you to quickly and easily report problems in your neighborhood, track their status, collect points, and contribute to a cleaner and safer environment.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "You can use this button to turn notifications on or off.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Location tracking service:",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 18.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    var isServiceRunning = remember { mutableStateOf(loadServiceState(context)) }

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                val startIntent = Intent(context, LocationService::class.java).apply {
                                    action = LocationService.START // Ili LocationService.START ako želiš stalno praćenje
                                }
                                context.startService(startIntent)
                                isServiceRunning.value = true
                                saveServiceState(context, true)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isServiceRunning.value) MaterialTheme.colorScheme.primary else Color.Gray
                            ),
                            enabled = !isServiceRunning.value
                        ) {
                            Text("Turn ON")
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Button(
                            onClick = {
                                val stopIntent = Intent(context, LocationService::class.java).apply {
                                    action = LocationService.STOP
                                }
                                context.startService(stopIntent)
                                isServiceRunning.value = false
                                saveServiceState(context, false)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isServiceRunning.value) MaterialTheme.colorScheme.primary else Color.Gray
                            ),
                            enabled = isServiceRunning.value
                        ) {
                            Text("Turn OFF")
                        }
                    }

                }
            }
        )
    }


}
