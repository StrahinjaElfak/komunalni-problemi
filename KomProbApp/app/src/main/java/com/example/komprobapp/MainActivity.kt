package com.example.komprobapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.komprobapp.View.Screen.HomeScreen
import com.example.komprobapp.View.Screen.LoginScreen
import com.example.komprobapp.View.Screen.RegisterScreen
import com.example.komprobapp.ui.theme.KomProbAppTheme
import com.example.komprobapp.model.Repository.UserRepository
import com.example.komprobapp.model.DataSource.UserRemoteDataSource
import kotlin.getValue
import com.example.komprobapp.viewmodel.RegisterViewModel
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import com.example.komprobapp.ui.theme.WhiteColor
import androidx.compose.runtime.getValue
import androidx.core.app.ActivityCompat
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.komprobapp.View.Screen.LeaderboardScreen
import com.example.komprobapp.View.Screen.MapScreen
import com.example.komprobapp.View.Screen.UserInfoScreen
import com.example.komprobapp.View.Screen.TableScreen
import com.google.firebase.firestore.GeoPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val permissionsToRequest = mutableListOf<String>()

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
            }

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // API 33+
                if (ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            if (permissionsToRequest.isNotEmpty()) {
                ActivityCompat.requestPermissions(
                    this,
                    permissionsToRequest.toTypedArray(),
                    1
                )
            }
        }

        setContent {
            KomProbAppTheme(
                darkTheme = false,
                dynamicColor = false
            ) {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = WhiteColor
                ) {
                    val intent = intent
                    if (intent.hasExtra("problemid") ) {
                        val problemId = intent.getStringExtra("problemid")
                        MainApp(problemId)
                    } else {
                        MainApp()
                    }

                }

            }
        }

    }
}


@Composable
fun MainApp(navigateTo: String? = null) {

    val isUserLoggedIn = FirebaseAuth.getInstance().currentUser != null
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    LaunchedEffect(navigateTo) {
        if (navigateTo != null) {
            navController.navigate(Screens.Map.name+"/${navigateTo}") {
                launchSingleTop = true
            }
        }
    }
    NavHost(
        navController = navController,
        startDestination = if(isUserLoggedIn) Screens.Home.name else Screens.Login.name
    ) {
        composable(route = Screens.Register.name) {
            RegisterScreen(onRegisterClicked={navController.navigate(Screens.Home.name) {
                popUpTo(Screens.Register.name) { inclusive = true }
            } })
        }
        composable(route = Screens.Login.name) {
            LoginScreen(onLoginClicked ={navController.navigate(Screens.Home.name) {
                popUpTo(Screens.Login.name) { inclusive = true }}},
                onSignClicked = {navController.navigate(Screens.Register.name)}
             )
        }
        composable(route = Screens.Home.name) {
            HomeScreen(
                onLogoutClicked={navController.navigate(Screens.Login.name){
                popUpTo(Screens.Login.name) { inclusive = true }}},

                NavMain={if (currentRoute != Screens.Home.name){
                    navController.navigate(Screens.Home.name){
                    popUpTo(navController.graph.startDestinationId) {inclusive = true}
                       launchSingleTop = true}}},
                NavMap={ if (currentRoute != Screens.Map.name) {
                    navController.navigate(Screens.Map.name+"/ ") {
                        launchSingleTop = true
                    }
                }},
                currentRoute = currentRoute,
                NavUserDetails ={ uid -> navController.navigate("${Screens.UserInfo.name}/${uid}")},
                NavBord = {if (currentRoute != Screens.Leaderboard.name) {
                   navController.navigate(Screens.Leaderboard.name) {
                      launchSingleTop = true
                   }}},
                NavTable = {if (currentRoute != Screens.Table.name) {
                    navController.navigate(Screens.Table.name) {
                        launchSingleTop = true
                    }
                }

                })

        }

        composable(route = Screens.Map.name+"/{problemId}",
            arguments = listOf(
                navArgument("problemId") { type = NavType.StringType },
            )) {backStackEntry ->
            val problemId = backStackEntry.arguments?.getString("problemId") ?: ""

            MapScreen(
                NavMain={if (currentRoute != Screens.Home.name){
                    navController.navigate(Screens.Home.name){
                        popUpTo(navController.graph.startDestinationId) {inclusive = true}
                        launchSingleTop = true}}},
                NavMap={ if (currentRoute != Screens.Map.name) {
                    navController.navigate(Screens.Map.name+"/ ") {
                        launchSingleTop = true
                    }
                }},
            currentRoute = currentRoute,
            NavUserInfo = { uid ->
                    navController.navigate("${Screens.UserInfo.name}/${uid}")
                },
                NavBord ={if (currentRoute != Screens.Leaderboard.name) {
                    navController.navigate(Screens.Leaderboard.name) {
                        launchSingleTop = true
                    }}},
                NavTable = {if (currentRoute != Screens.Table.name) {
                    navController.navigate(Screens.Table.name) {
                        launchSingleTop = true
                    }
                }

                },
                notiProblemId =problemId )



        }

        composable(route = Screens.UserInfo.name+ "/{userId}",
            arguments = listOf(navArgument("userId") {
                type = NavType.StringType
            })) {
                backStackEntry ->
            val userId: String = backStackEntry.arguments?.getString("userId")!!
            UserInfoScreen(uid = userId)
        }
        composable(route = Screens.Leaderboard.name) {
            LeaderboardScreen(
                NavMain={if (currentRoute != Screens.Home.name){
                    navController.navigate(Screens.Home.name){
                        popUpTo(navController.graph.startDestinationId) {inclusive = true}
                        launchSingleTop = true}}},
                NavMap={ if (currentRoute != Screens.Map.name) {
                    navController.navigate(Screens.Map.name+"/ ") {
                        launchSingleTop = true
                    }
                }},
                currentRoute = currentRoute,
                NavUserInfo = { uid ->
                    navController.navigate("${Screens.UserInfo.name}/${uid}")
                },
                NavBord ={if (currentRoute != Screens.Leaderboard.name) {
                    navController.navigate(Screens.Leaderboard.name) {
                        launchSingleTop = true
                    }}} ,
                NavTable = {if (currentRoute != Screens.Table.name) {
                    navController.navigate(Screens.Table.name) {
                        launchSingleTop = true
                    }
                }

                })
        }
        composable(route = Screens.Table.name) {
            TableScreen(NavMain={if (currentRoute != Screens.Home.name){
                navController.navigate(Screens.Home.name){
                    popUpTo(navController.graph.startDestinationId) {inclusive = true}
                    launchSingleTop = true}}},
                NavMap={ if (currentRoute != Screens.Map.name) {
                    navController.navigate(Screens.Map.name+"/ ") {
                        launchSingleTop = true
                    }
                }},
                currentRoute = currentRoute,
                NavUserInfo = { uid ->
                    navController.navigate("${Screens.UserInfo.name}/${uid}")
                },
                NavBord ={if (currentRoute != Screens.Leaderboard.name) {
                    navController.navigate(Screens.Leaderboard.name) {
                        launchSingleTop = true
                    }}},
                NavTable = {if (currentRoute != Screens.Table.name) {
                     navController.navigate(Screens.Table.name) {
                        launchSingleTop = true
                     }
                 }

                })
        }
        }
    }




enum class Screens {
    Register,
    Login,
    Home,
    Map,
    UserInfo,
    Leaderboard,
    Table
}