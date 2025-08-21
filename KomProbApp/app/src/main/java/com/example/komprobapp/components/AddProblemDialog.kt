package com.example.komprobapp.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import com.example.komprobapp.R
import com.google.android.gms.maps.model.LatLng
import com.example.komprobapp.model.Model.Problem
import com.example.komprobapp.components.InputField
import com.example.komprobapp.ui.theme.Primary
import com.example.komprobapp.viewmodel.ProblemViewModel
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.with
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.dp
import com.example.komprobapp.ui.theme.WhiteColor

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AddProblemDialog(
    modifier: Modifier = Modifier,
    location: LatLng,
    viewModel: ProblemViewModel,
    onClose: () -> Unit
) {
    val problemInfo = remember {
        mutableStateOf(Problem())
    }
    val imageUri = remember { mutableStateOf(Uri.EMPTY) }

    val isMarkerSaved = viewModel.isMarkerSaved.collectAsState()
    val isLoading = remember { mutableStateOf(false) }
    LaunchedEffect(isMarkerSaved.value) {
        if (isMarkerSaved.value) {
            isLoading.value = false
            viewModel.resetMarkerSaved()
            onClose()
        }
    }
    Dialog(onDismissRequest = { onClose() }) {
        Column(
            modifier = Modifier
                .wrapContentSize()
                .background(
                    color = WhiteColor,
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.padding_small))
                )
                .padding(dimensionResource(id = R.dimen.padding_large))
                .verticalScroll(state = rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Add Problem",
                style = MaterialTheme.typography.headlineMedium
            )

            AnimatedContent(
                targetState = isLoading.value,
                transitionSpec = {
                    fadeIn() with fadeOut()
                },
                label = "DialogContentAnimation"
            ) { loading ->
                if (loading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = dimensionResource(id = R.dimen.padding_large)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Primary)
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        InputField(
                            value = problemInfo.value.title,
                            onValueChange = { problemInfo.value = problemInfo.value.copy(title = it) },
                            label = R.string.title
                        )
                        InputField(
                            value = problemInfo.value.description,
                            onValueChange = {
                                problemInfo.value = problemInfo.value.copy(description = it)
                            },
                            label = R.string.description,
                            singleLine = false,
                            painter = painterResource(id = R.drawable.description_icon)
                        )

                        DropdownMenu(
                            optionsList = listOf(
                                "Putevi i saobraćaj", "Javna rasveta", "Otpad i čistoća",
                                "Zeleni prostor", "Voda i kanalizacija", "Javna bezbednost"
                            ),
                            value = problemInfo.value.category,
                            onValueChange = {
                                problemInfo.value = problemInfo.value.copy(category = it)
                            },
                            label = R.string.category,
                            modifier = Modifier
                                .background(WhiteColor, shape = RoundedCornerShape(8.dp))
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    isLoading.value = true
                                    viewModel.addProblem(
                                        problemInfo.value.title,
                                        problemInfo.value.description,
                                        problemInfo.value.category,
                                        location
                                    )
                                },
                                enabled = problemInfo.value.let {
                                    it.title.isNotBlank() && it.description.isNotBlank()
                                            && it.category.isNotBlank()
                                }
                            ) {
                                Text(text = stringResource(id = R.string.save))
                            }
                            Button(onClick = {
                                problemInfo.value = Problem()
                                onClose()
                            }) {
                                Text(text = stringResource(id = R.string.close))
                            }
                        }
                    }
                }
            }
        }
    }
}