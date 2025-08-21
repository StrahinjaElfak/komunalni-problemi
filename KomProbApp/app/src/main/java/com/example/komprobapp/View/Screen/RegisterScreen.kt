package com.example.komprobapp.View.Screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.example.komprobapp.viewmodel.RegisterViewModel
import com.example.komprobapp.components.TextFieldComponent
import com.example.komprobapp.components.NormalTextComponent
import com.example.komprobapp.components.HeadingTextComponent
import com.example.komprobapp.components.MyPasswordTextField
import   com.example.komprobapp.components.ButtonComponent
import com.example.komprobapp.R
import com.example.komprobapp.viewmodel.RegistrationState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material3.Surface
@Composable
fun RegisterScreen(viewModel: RegisterViewModel=hiltViewModel(),onRegisterClicked: () -> Unit){
    val context = LocalContext.current


    var fullName by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }


    //var imageUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val registrationState by viewModel.registrationState.collectAsState()

    // Kreiramo launcher za biranje slike iz galerije
//    val launcher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.StartActivityForResult()
//    ) { result ->
//        if (result.resultCode == Activity.RESULT_OK) {
//            // Dobijamo URI odabrane slike
//            imageUri = result.data?.data
//        }
//    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        // Ovde ide tvoj Column...

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(28.dp)
                .background(Color.White),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
                    .background(Color.White)
            ) {

                Spacer(modifier = Modifier.height(20.dp))
                NormalTextComponent(value = "Hey there")
                HeadingTextComponent(value = "Create an account")
                Spacer(modifier = Modifier.height(20.dp))

                TextFieldComponent(
                    labelValue = "Username",
                    painterResource(id = R.drawable.profile),
                    value = username,
                    onValueChange = { username = it }
                )
                TextFieldComponent(
                    labelValue = "Fullname",
                    painterResource = painterResource(id = R.drawable.profile),
                    value = fullName,
                    onValueChange = { fullName = it }
                )
                TextFieldComponent(
                    labelValue = "Email",
                    painterResource = painterResource(id = R.drawable.email),
                    value = email,
                    onValueChange = { email = it }
                )

                TextFieldComponent(
                    labelValue = "Phone",
                    painterResource = painterResource(id = R.drawable.phone),
                    value = phone,
                    onValueChange = { phone = it }
                )

                MyPasswordTextField(
                    labelValue = "Password",
                    painterResource = painterResource(id = R.drawable.password),
                    value = password,
                    onValueChange = { password = it }
                )

                Spacer(modifier = Modifier.height(20.dp))

//            ButtonComponent(value = "Choose Photo") {
//                val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
//                launcher.launch(intent)
//            }

//            imageUri?.let { uri ->
//                Spacer(modifier = Modifier.height(16.dp))
//                Box(
//                    modifier = Modifier.fillMaxWidth(),
//                    contentAlignment = Alignment.Center
//                ) {
//                    AsyncImage(
//                        model = uri,
//                        contentDescription = null,
//                        modifier = Modifier
//                            .size(150.dp)
//                            .padding(8.dp),
//                        contentScale = ContentScale.Crop
//                    )
//                }
//            }

                Spacer(modifier = Modifier.height(20.dp))

                ButtonComponent(value = "Register", onClick = {
                    val usernameError = viewModel.validateUsername(username)
                    val fullnameError = viewModel.validateFullName(fullName)
                    val phoneNumberError = viewModel.validatePhoneNumber(phone)
                    val emailError = viewModel.validateEmail(email)
                    val passwordError = viewModel.validatePassword(password)
                    //val imageError = viewModel.validateImage(imageUri)

                    when {
                        usernameError != null -> {
                            Toast.makeText(context, usernameError, Toast.LENGTH_SHORT).show()
                        }

                        fullnameError != null -> {
                            Toast.makeText(context, fullnameError, Toast.LENGTH_SHORT).show()
                        }

                        phoneNumberError != null -> {
                            Toast.makeText(context, phoneNumberError, Toast.LENGTH_SHORT).show()
                        }

                        emailError != null -> {
                            Toast.makeText(context, emailError, Toast.LENGTH_SHORT).show()
                        }

                        passwordError != null -> {
                            Toast.makeText(context, passwordError, Toast.LENGTH_SHORT).show()
                        }
//                    imageError != null -> {
//                        Toast.makeText(context, imageError, Toast.LENGTH_SHORT).show()
//                    }
                        else -> {
                            // Sve validacije su prošle, pokreće se registracija
                            viewModel.registerUser(
                                username,
                                email,
                                password,
                                fullName,
                                phone  /*,imageUri */
                            )
                        }
                    }
                })

                when (registrationState) {
                    is RegistrationState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Spacer(modifier = Modifier.height(10.dp))
                            CircularProgressIndicator()
                        }
                    }

                    is RegistrationState.Success -> {
                        Toast.makeText(context, "Registration successful!", Toast.LENGTH_SHORT)
                            .show()
                        LaunchedEffect(Unit) {

                            onRegisterClicked()
                        }
                    }

                    is RegistrationState.Error -> {
                        val errorMessage = (registrationState as RegistrationState.Error).message
                        LaunchedEffect(Unit) {
                            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    }

                    else -> Unit
                }
            }
        }
    }}

