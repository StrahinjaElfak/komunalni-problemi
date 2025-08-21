package com.example.komprobapp.View.Screen

import android.Manifest
import android.widget.ToggleButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.komprobapp.viewmodel.ProblemViewModel
import com.example.komprobapp.R
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.komprobapp.components.BottomNavigationBar
import com.example.komprobapp.components.ProblemCard
import com.example.komprobapp.components.ProblemDetailsDialog
import com.example.komprobapp.model.Model.Problem
import com.example.komprobapp.ui.theme.Primary
import com.example.komprobapp.ui.theme.WhiteColor
import com.example.komprobapp.viewmodel.UserViewModel

@Composable
fun TableScreen(
    modifier: Modifier = Modifier,
    viewModel: ProblemViewModel = hiltViewModel(),
    userViewModel: UserViewModel= hiltViewModel(),
    NavUserInfo: (String) -> Unit,
    NavMain: () -> Unit,
    NavMap: () -> Unit,
    currentRoute: String?,
    NavBord: () -> Unit,
    NavTable:()-> Unit
) {
    val problems = viewModel.allProblems.collectAsState()
    val isThanked = viewModel.thankedState.collectAsState()
    LaunchedEffect(Unit) {
        userViewModel.getCurrentUser()
    }

    val currentUser= userViewModel.currentUser.collectAsState()
    val Montserrat = FontFamily(
        Font(R.font.montserratblack, weight = FontWeight.Black)
    )
    var selectedTabIndex = remember { mutableStateOf(0) }
    val clickedProblem = remember { mutableStateOf<Problem?>(null) }
    Scaffold(
        bottomBar = {
            BottomNavigationBar(NavMain, NavMap, NavBord,currentRoute,NavTable )
        },
        content = { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(WhiteColor),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn {
                    item {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = dimensionResource(id = R.dimen.padding_medium))
                                .background(Primary),
                            text = stringResource(id = R.string.all_problems),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = Montserrat,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 30.sp//
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                    item {
                        TabRow(selectedTabIndex = selectedTabIndex.value,
                            modifier = Modifier.background(WhiteColor)
                                .padding(bottom = 5.dp)
                            ) {
                            Tab(
                                selected = selectedTabIndex.value == 0,
                                onClick = { selectedTabIndex.value = 0 },
                                text = { Text("All") },
                                modifier = Modifier.background(WhiteColor)
                            )
                            Tab(
                                selected = selectedTabIndex.value == 1,
                                onClick = { selectedTabIndex.value= 1 },
                                text = { Text("Yours") },
                                modifier = Modifier.background(WhiteColor)
                            )
                        }
                    }

                    val dateSortedProblems = problems.value.sortedByDescending { it.date.toDate() }

                    val sortedProblems = if (selectedTabIndex.value == 1) {
                        dateSortedProblems.filter { it.uid == currentUser.value!!.uid }
                    } else {
                        dateSortedProblems
                    }

                    items(sortedProblems) { problem ->

                        ProblemCard(
                            problem = problem,
                            viewmodel = viewModel,
                            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_small)),
                            onClick = {clickedProblem.value=problem}
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_xl)))
                    }
                }
                if (clickedProblem.value != null) {
                    val probid = clickedProblem.value!!.id
                    ProblemDetailsDialog(
                        onClose = {
                            clickedProblem.value = null
                            viewModel.resetThankedLoadState()
                        },
                        problem =clickedProblem.value!!,
                        NavUserInfo = NavUserInfo,
                        isThanked = isThanked.value,
                        onThankedToggle = {
                            viewModel.handleThankYou(probid)
                        },
                        onSolved = {
                            viewModel.problemSolved(it)
                            viewModel.getAllProblems()
                        },
                        isCurrentUser = userViewModel.isCurrentUser(clickedProblem.value!!.uid),
                        viewModel = viewModel,
                        uviewModel = userViewModel
                    )
                }
            }
        })
}

