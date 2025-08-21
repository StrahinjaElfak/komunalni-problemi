package com.example.komprobapp.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.komprobapp.R
import com.example.komprobapp.model.Model.User
import com.example.komprobapp.ui.theme.LightBlue
import com.example.komprobapp.ui.theme.Primary
import com.example.komprobapp.ui.theme.WhiteColor

@Composable
fun UserCard(
    modifier: Modifier = Modifier,
    user: User,
    NavUserInfo: (String) -> Unit,
    Color:Color,
    onClick: ()-> Unit
) {

    Card(
        modifier = modifier.clickable {
            onClick()
            NavUserInfo(user.uid)
        },
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.elevation_medium)
        ),

        colors = CardDefaults.cardColors(
            containerColor = Color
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
                        text = user.fullName,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }

                Text(
                    text = user.points.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
        }
    }

}