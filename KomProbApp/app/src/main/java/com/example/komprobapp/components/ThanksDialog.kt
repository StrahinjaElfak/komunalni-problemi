package com.example.komprobapp.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.komprobapp.model.Model.User
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.dimensionResource
import com.example.komprobapp.R
import com.example.komprobapp.model.Model.Problem
import com.example.komprobapp.ui.theme.LightBlue
import com.example.komprobapp.ui.theme.Primary
import com.example.komprobapp.viewmodel.UserViewModel

@Composable
fun ThanksListDialog(
    onDismiss: () -> Unit,
    NavUserInfo: (String) -> Unit,
    userViewModel: UserViewModel,
    problem: Problem,
    onClick: ()-> Unit
) {

    val thankedUsers= userViewModel.thankedUsers.collectAsState()
    val isThankLoaded = userViewModel.isThankedLoaded.collectAsState()
    val isLoading = remember { mutableStateOf(true) }
    LaunchedEffect(Unit)
    {
        userViewModel.getThankedUsers(problem.id)
    }

    LaunchedEffect(isThankLoaded.value) {
        if (isThankLoaded.value) {
            isLoading.value = false
            userViewModel.resetThankedLoadState()

        }
    }

    Dialog(onDismissRequest ={   isLoading.value = true
        onDismiss()} ) {
        Column(
            modifier = Modifier
                .size(width = 300.dp, height = 400.dp)
                .background(Color.White, shape = RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Users who thanked",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            if (isLoading.value) {
                // Prikaz loading indikatora dok se podaci učitavaju
                androidx.compose.material3.CircularProgressIndicator(
                    color = Primary,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 50.dp)
                )
            } else {

                LazyColumn {
                    items(thankedUsers.value) { user ->
                        UserCard(
                            user = user,
                            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_small)),
                            NavUserInfo = NavUserInfo,
                            Color = LightBlue,
                            onClick = onClick
                        )
                    }
                }
            }

        }
    }
}