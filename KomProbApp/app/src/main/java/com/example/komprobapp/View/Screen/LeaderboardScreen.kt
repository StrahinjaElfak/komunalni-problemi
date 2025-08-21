package com.example.komprobapp.View.Screen

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.rememberImagePainter
import com.example.komprobapp.R
import com.example.komprobapp.components.BottomNavigationBar
import com.example.komprobapp.components.UserCard
import com.example.komprobapp.viewmodel.UserState
import com.example.komprobapp.viewmodel.UserViewModel
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.font.FontFamily
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.komprobapp.ui.theme.LightBlue
import com.example.komprobapp.ui.theme.Primary
import com.example.komprobapp.ui.theme.WhiteColor
import androidx.compose.ui.text.font.Font





@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen( userViewModel: UserViewModel = hiltViewModel(),
                       NavMain: () -> Unit,
                       NavMap: () -> Unit,
                       currentRoute: String?,
                       NavUserInfo: (String) -> Unit,
                       NavBord: () -> Unit,
                       NavTable:()-> Unit) {
    val userState = userViewModel.userState.collectAsState()
val users= userViewModel.allUsers.collectAsState()
    // Pozivamo fetchAllUsers da učitamo podatke
    LaunchedEffect(Unit) {
        userViewModel.getAllUsers()
    }
    val Montserrat = FontFamily(
        Font(R.font.montserratblack, weight = FontWeight.Black)
    )
    Scaffold(
        bottomBar = {
            BottomNavigationBar(NavMain, NavMap, NavBord,currentRoute, NavTable )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(WhiteColor)
        ) {
    LazyColumn{
        item {
            Text(
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(id = R.dimen.padding_medium))
                    .background(Primary),
                text = stringResource(id = R.string.leaderboard),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = Montserrat,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 30.sp//
                        ),
                textAlign = TextAlign.Center
            )
        }
        itemsIndexed(users.value) { index, user ->
            val Color = when (index) {
                0 -> Color(0xFFFFEB7A) // Zlatna
                1 -> Color(0xFFD3D4D4) // Srebrna
                2 -> Color(0xFFE6A76D) // Bronzana
                else -> LightBlue // Podrazumevana boja
            }

            UserCard(
                user = user,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_small)),
                NavUserInfo=NavUserInfo,
                Color=Color,
                onClick = {}
            )
        }
        item {
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_xl)))
        }
    }


} }}

