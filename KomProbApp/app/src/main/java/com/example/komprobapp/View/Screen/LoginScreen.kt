package com.example.komprobapp.View.Screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.komprobapp.viewmodel.LoginViewModel
import com.example.komprobapp.components.MyPasswordTextField
import com.example.komprobapp.components.NormalTextComponent
import com.example.komprobapp.components.HeadingTextComponent
import com.example.komprobapp.components.TextFieldComponent
import com.example.komprobapp.components.ButtonComponent
import com.example.komprobapp.components.ClickableLoginTextComponent
import com.example.komprobapp.components.DividerTextComponent
import com.example.komprobapp.viewmodel.RegistrationState
import com.example.komprobapp.R
import com.example.komprobapp.ui.theme.Primary


@Composable
fun LoginScreen(viewModel: LoginViewModel= hiltViewModel(), onLoginClicked: () -> Unit, onSignClicked: () -> Unit){
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val loginState by viewModel.loginState.collectAsState()
    val context = LocalContext.current

    Surface(
        color = Color.White,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(28.dp)


    ) {
        Column(
            modifier = Modifier.background(Color.White)) {

            Spacer(modifier = Modifier.height(20.dp))
            NormalTextComponent(value = "Hey there")
            HeadingTextComponent(value = "Welcome!")
            Spacer(modifier = Modifier.height(20.dp))


            TextFieldComponent(
                labelValue = "Email",
                painterResource(id = R.drawable.email),
                value = email,
                onValueChange = { email = it }
            )
            MyPasswordTextField(
                value = password,
                onValueChange = { password = it },
                labelValue = "Password",
               painterResource(id = R.drawable.password)
            )

            Spacer(modifier = Modifier.height(30.dp))

            ButtonComponent(value = "Login", onClick = {
                if (email.isNotEmpty() && password.isNotEmpty()) {
                    viewModel.loginUser(email, password)
                } else {
                    Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                }
            })

            when (loginState) {
                is RegistrationState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize()
                             .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Primary)
                    }
                }
                is RegistrationState.Success -> {
                    LaunchedEffect(Unit) {
                        Toast.makeText(context, "Login successful!", Toast.LENGTH_SHORT).show()
                        onLoginClicked()

                    }
                }
                is RegistrationState.Error -> {
                    val errorMessage = (loginState as RegistrationState.Error).message
                    LaunchedEffect(Unit) {
                        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    }
                }
                else -> Unit
            }

            Spacer(modifier = Modifier.height(10.dp))

            DividerTextComponent()

            ClickableLoginTextComponent (tryingToLogin = false, onTextSelected = {
                onSignClicked()
            })

        }
    }
}