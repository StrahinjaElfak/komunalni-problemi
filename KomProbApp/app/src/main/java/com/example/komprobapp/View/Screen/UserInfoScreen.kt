package com.example.komprobapp.View.Screen

import android.graphics.ColorFilter
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.komprobapp.R
import com.example.komprobapp.components.LabelWithText
import com.example.komprobapp.ui.theme.LightBlue
import com.example.komprobapp.ui.theme.Primary
import com.example.komprobapp.ui.theme.WhiteColor
import com.example.komprobapp.viewmodel.UserViewModel

@Composable
fun UserInfoScreen(
    modifier: Modifier = Modifier,
    uid: String,
    viewModel: UserViewModel = hiltViewModel()
) {
    val user by viewModel.currentUser.collectAsState()
    viewModel.getUserbyId(uid)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)), // svetloplava pozadina
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .background(
                    color = WhiteColor,
                    shape = RoundedCornerShape(40.dp) // elipsasto zaobljeni oblik
                )
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = Primary, // promeni boju ovde
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(LightBlue)
                    .padding(16.dp)
            )


            Text(
                text = stringResource(id = R.string.user_details),
                style = MaterialTheme.typography.headlineLarge,
            )

            Spacer(modifier = Modifier.height(8.dp))

            user?.let {
                LabelWithText(label = R.string.full_name, text = it.fullName)
                LabelWithText(label = R.string.username, text = it.username)
                LabelWithText(label = R.string.phone, text = it.phoneNumber)
                LabelWithText(label = R.string.email, text = it.email)
                LabelWithText(label = R.string.points, text = it.points.toString())
            }
        }
    }
}