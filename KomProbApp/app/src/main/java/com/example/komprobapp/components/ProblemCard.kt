package com.example.komprobapp.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.komprobapp.model.Model.Problem
import com.example.komprobapp.R
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.komprobapp.ui.theme.LightBlue
import com.example.komprobapp.ui.theme.WhiteColor
import com.example.komprobapp.viewmodel.ProblemViewModel
import com.example.komprobapp.viewmodel.UserViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ProblemCard(
    modifier: Modifier = Modifier,
    problem: Problem,
    viewmodel: ProblemViewModel,
    onClick: () -> Unit
) {
    val showProblemDetailsDialog = remember { mutableStateOf(false) }
    val isThanked = viewmodel.thankedState.collectAsState()
    val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val formattedDate = formatter.format(problem.date.toDate())

    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.elevation_medium)
        ),
        colors = CardDefaults.cardColors(
            containerColor = if(problem.solved==false){Color(0xFFFFA6A6)}else Color(0xFFB9FBC0),
            contentColor = Color.Unspecified
        )

    ) {
        Row (
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_small)),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {


            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = dimensionResource(id = R.dimen.padding_small)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(id = R.dimen.padding_small)),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = problem.title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier
                            .background(WhiteColor, shape = RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color(0xFF2C2C2C)
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF2C2C2C)
                    )
                }
                Icon(
                    modifier = Modifier.clickable {
                      onClick()
                    },
                    imageVector = Icons.Filled.Info,
                    contentDescription = "",
                    tint = Color.White)

            }
        }
    }

}