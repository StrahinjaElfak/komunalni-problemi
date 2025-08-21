package com.example.komprobapp.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.komprobapp.R
import com.example.komprobapp.Screens

@Composable
fun BottomNavigationBar(NavMain: () -> Unit, NavMap: () -> Unit,NavBord: () -> Unit, currentRoute: String?,NavTable: () -> Unit) {

    // val currentRoute = navController.currentBackStackEntry?.destination?.route
    val LightBlueIndicator = Color(0xFFBBDEFB)
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = Color.White
    ) {

        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Home", modifier = Modifier.size(24.dp)) },
            label = { Text("Home") },
            selected = currentRoute == Screens.Home.name,
            onClick = {
                NavMain()

            } ,
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                unselectedIconColor = Color.White,
                selectedTextColor = Color.White,
                unselectedTextColor = Color.White,
                indicatorColor = LightBlueIndicator
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.LocationOn, contentDescription = "Map", modifier = Modifier.size(24.dp)) },
            label = { Text("Map") },
            selected = currentRoute== Screens.Map.name,
            onClick = {
                NavMap()

            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                unselectedIconColor = Color.White,
                selectedTextColor = Color.White,
                unselectedTextColor = Color.White,
                indicatorColor = LightBlueIndicator
            )
        )
        NavigationBarItem(
            icon = { Icon(painter = painterResource(id = R.drawable.table), contentDescription = "Table", modifier = Modifier.size(24.dp)) },
            label = { Text("Table") },
            selected =currentRoute == Screens.Table.name,
            onClick = {
                NavTable()
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                unselectedIconColor = Color.White,
                selectedTextColor = Color.White,
                unselectedTextColor = Color.White,
                indicatorColor = LightBlueIndicator
            )
        )
        NavigationBarItem(
            icon = { Icon(painter = painterResource(id = R.drawable.leaderboard), contentDescription = "Leaderboard", modifier = Modifier.size(24.dp)) },
            label = { Text("Leaderboard") },
            selected = currentRoute == Screens.Leaderboard.name,
            onClick = {
                    NavBord()
//
//                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                unselectedIconColor = Color.White,
                selectedTextColor = Color.White,
                unselectedTextColor = Color.White,
                indicatorColor = LightBlueIndicator
            )
        )
    }
}

