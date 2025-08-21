package com.example.komprobapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerDefaults
import androidx.compose.material3.DateRangePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import java.util.Locale
import com.example.komprobapp.R
import com.example.komprobapp.model.Model.Filter
import com.example.komprobapp.viewmodel.ProblemViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersDialog(
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    filter: Filter,
    onApplyFilters: (Filter) -> Unit,

) {
    var distanceSliderPosition by remember { mutableFloatStateOf((filter.distance / 100).toFloat()) }

    var dateRangePickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = filter.startDate,
        initialSelectedEndDateMillis = filter.endDate
    )

    val newFiltersState = remember {
        mutableStateOf(filter)
    }

    var isDateDialogOpen by remember {
        mutableStateOf(false)
    }



    Dialog(onDismissRequest = { onClose() }) {
        Column(
            modifier = Modifier
                .wrapContentSize()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.padding_small))
                )
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.filters),
                style = MaterialTheme.typography.headlineMedium
            )
            DropdownMenu(
                optionsList = listOf(
                    "Putevi i saobraćaj", "Javna rasveta", "Otpad i čistoća",
                    "Zeleni prostor", "Voda i kanalizacija", "Javna bezbednost"
                ),
                value = newFiltersState.value.category,
                onValueChange = { newFiltersState.value = newFiltersState.value.copy(category = it) },
                label = R.string.category
            )
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))



            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LabelWithText(label = R.string.distance, text = "")
                    Slider(
                        value = distanceSliderPosition,
                        steps = 20,
                        onValueChange = { distanceSliderPosition = it },
                        valueRange = 1f..100f,
                        onValueChangeFinished = {
                            newFiltersState.value = newFiltersState.value.copy(
                                distance = distanceSliderPosition.toInt() * 100)
                        }
                    )
                }
                Text(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(end = dimensionResource(id = R.dimen.padding_medium)),
                    text = "${(distanceSliderPosition.toInt() * 100)}m",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LabelWithText(label = R.string.date, text = "")
                Button(onClick = { isDateDialogOpen = true }) {
                    Text(text = stringResource(id = R.string.select))
                }
            }

            if (isDateDialogOpen) {
                DatePickerDialog(
                    modifier = Modifier.padding(vertical = dimensionResource(id = R.dimen.padding_medium)),
                    onDismissRequest = { isDateDialogOpen = false },
                    confirmButton = {
                        Button(
                            onClick = {
                                newFiltersState.value = newFiltersState.value.copy(
                                    startDate = dateRangePickerState.selectedStartDateMillis,
                                    endDate = dateRangePickerState.selectedEndDateMillis
                                )
                                isDateDialogOpen = false
                            },
                            enabled = dateRangePickerState.selectedEndDateMillis != null
                                    && dateRangePickerState.selectedStartDateMillis != null
                        ) {
                            Text(text = stringResource(id = R.string.select))
                        }
                    },
                    dismissButton = {
                        Button(onClick = { isDateDialogOpen = false }) {
                            Text(text = stringResource(id = R.string.close))
                        }
                    }
                ) {
                    DateRangePicker(
                        state = dateRangePickerState,
                        headline = { DateRangePickerDefaults.DateRangePickerHeadline(
                            selectedStartDateMillis = dateRangePickerState.selectedStartDateMillis,
                            selectedEndDateMillis = dateRangePickerState.selectedEndDateMillis,
                            displayMode = dateRangePickerState.displayMode,
                            dateFormatter = remember { DatePickerDefaults.dateFormatter() },
                            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_small))
                        ) }
                    )
                }
            }



            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = {
                    onApplyFilters(newFiltersState.value)
                    onClose()
                }) {
                    Text(text = stringResource(id = R.string.apply))
                }
                Button(onClick = {
                    onApplyFilters(Filter())
                    newFiltersState.value = Filter()
                    distanceSliderPosition = 100f
                    dateRangePickerState = DateRangePickerState(locale = Locale("Serbia"))

                }) {
                    Text(text = stringResource(id = R.string.clear))
                }
            }
            Button(onClick = {
                onClose()
            }) {
                Text(text = stringResource(id = R.string.close))
            }
        }
    }
}

