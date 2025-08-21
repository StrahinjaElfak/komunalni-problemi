package com.example.komprobapp.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.komprobapp.model.Model.Problem
import com.example.komprobapp.R
import com.example.komprobapp.ui.theme.LightBlue
import com.example.komprobapp.ui.theme.Primary
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

import com.example.komprobapp.viewmodel.ProblemViewModel
import com.example.komprobapp.viewmodel.UserViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ProblemDetailsDialog(
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    problem: Problem,
    NavUserInfo: (String) -> Unit,
    isThanked: Boolean,
    onThankedToggle: () -> Unit,
    onSolved: (String) -> Unit,
    isCurrentUser: Boolean,
    viewModel: ProblemViewModel,
    uviewModel: UserViewModel
) {
    val isThankLoaded = viewModel.isThankedLoaded.collectAsState()
    val isLoading = remember { mutableStateOf(true) }
    val showThanksDialog = remember { mutableStateOf(false) }
    val showConfirmDialog = remember { mutableStateOf(false) }
    LaunchedEffect(problem.id)
    {
        uviewModel.getCurrentUser()
        viewModel.hasUserThanked(problem.id)
    }
    LaunchedEffect(isThankLoaded.value) {
        if (isThankLoaded.value) {
            isLoading.value = false
            viewModel.resetThankedLoadState()

        }
    }

    Dialog(onDismissRequest = { onClose() }) {

        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.padding_small))
                )
                .padding(dimensionResource(id = R.dimen.padding_small)),

            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Crossfade(
                targetState = isLoading.value,
                label = "DialogCrossfade"
            ) { isLoadingState ->
                if (isLoadingState) {
                    Box(
                        modifier = Modifier
                            .size(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Primary)
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                    ) {
                        Text(
                            color = Color.White,
                            text = problem.title,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Primary)
                                .padding(8.dp)
                        )
                        Text(
                            text = problem.category,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(LightBlue)
                                .padding(8.dp)
                                .widthIn(max = 200.dp)
                        )
                        Spacer(modifier = Modifier.height(15.dp))
                        Text(
                            text = problem.description,
                            textAlign = TextAlign.Start,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 0.dp, end = 8.dp, top = 4.dp, bottom = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(15.dp))
                        if (!isCurrentUser) {
                            ThankYouBox(
                                isChecked = isThanked,
                                onCheckedChange = onThankedToggle
                            )
                        }




                        Row(
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(onClick = {
                                showConfirmDialog.value = true

                            }) {
                                Text(text = stringResource(id = R.string.solved))
                            }
                            Button(onClick = {
                                onClose()
                                isLoading.value = true
                            }) {
                                Text(text = stringResource(id = R.string.close))
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            if (isCurrentUser) {
                                Text(
                                    text = "See All Thanks",
                                    color = Primary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .clickable {

                                            showThanksDialog.value = true


                                        }

                                )
                            }else {
                                Text(
                                    text = "Author details",
                                    color = Primary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .clickable {
                                            onClose()
                                            NavUserInfo(problem.uid)
                                        }
                                )
                            }
                            if (showThanksDialog.value) {

                                ThanksListDialog(
                                    onDismiss = { showThanksDialog.value = false },
                                    NavUserInfo = NavUserInfo,
                                    userViewModel = uviewModel,
                                    problem=problem,
                                    onClick={showThanksDialog.value=false
                                    onClose()}
                                )
                            }
                        }
                        if (showConfirmDialog.value) {
                           ConfirmDialog(
                               onNo = { showConfirmDialog.value = false },
                               onYes = { onSolved(problem.id)
                                   showConfirmDialog.value = false
                                   onClose()}
                           )
                        }
                        }
                    }
                }
            }
        }
    }


@Composable
fun ThankYouBox(
    isChecked: Boolean,
    onCheckedChange: () -> Unit
) {
    val boxColor = if (isChecked) Color(0xFFE8F5E9) else Color.White
    val borderColor = if (isChecked) Color(0xFF4CAF50) else Color.Gray

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .background(Color.White)
            .clickable(enabled = !isChecked) {
                onCheckedChange()
            }
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .border(2.dp, borderColor, RoundedCornerShape(4.dp))
                        .background(if (isChecked) Color(0xFF4CAF50) else Color.Transparent)
                ) {
                    if (isChecked) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Checked",
                            tint = Color.White,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isChecked) "Thank you!" else "Thank the user.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }


        }
    }
}


