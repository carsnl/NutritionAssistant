package com.fit2081.lai_32238436_nutritrack.views

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.fit2081.lai_32238436_nutritrack.R
import com.fit2081.lai_32238436_nutritrack.viewmodels.PatientViewModel
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navController: NavHostController,
    patientViewModel: PatientViewModel
) {
    val context = LocalContext.current

    // Inputs for registration form
    var userIdInput by rememberSaveable { mutableStateOf("") }
    var userIdIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var isUserIdError by rememberSaveable { mutableStateOf(false) }

    var nameInput by rememberSaveable { mutableStateOf("") }
    var isNameError by rememberSaveable { mutableStateOf(false) }

    var phoneNoInput by rememberSaveable { mutableStateOf("") }
    var isPhoneNoError by rememberSaveable { mutableStateOf(false) }
    var isIncorrectPhoneNumber by rememberSaveable { mutableStateOf(false) }

    var passwordInput by rememberSaveable { mutableStateOf("") }
    var isPasswordError by rememberSaveable { mutableStateOf(false) }

    var confirmPasswordInput by rememberSaveable { mutableStateOf("") }
    var isConfirmPasswordError by rememberSaveable { mutableStateOf(false) }

    // Dropdown
    var showUserIds by rememberSaveable { mutableStateOf(false) }

    var isInvalidId by rememberSaveable { mutableStateOf(false) }
    var isPreviouslyRegistered by rememberSaveable { mutableStateOf(false) }

    // Only show non-registsered users in dropdown
    val allUsers by patientViewModel.allUsers.collectAsState()
    val notRegisteredUsers = allUsers.filter { it.password == null || it.name == null }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Register",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Spacer(modifier = Modifier.padding(16.dp))

            // User ID
            ExposedDropdownMenuBox(
                expanded = showUserIds,
                onExpandedChange = { showUserIds = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = userIdInput,
                    onValueChange = {
                        userIdInput = it
                        isUserIdError = allUsers.none { it.userId == userIdInput }
                    },
                    isError = isUserIdError,
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryEditable, true)
                        .fillMaxWidth(),
                    readOnly = true,
                    label = {
                        Text(
                            text = "My ID (Provided by your Clinician)",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    placeholder = { Text("Select option") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showUserIds) }
                )
                ExposedDropdownMenu(
                    expanded = showUserIds,
                    onDismissRequest = { showUserIds = false }
                ) {
                    notRegisteredUsers.forEachIndexed { index, user ->
                        val id = user.userId
                        DropdownMenuItem(
                            text = { Text(id) },
                            onClick = {
                                userIdIndex = index
                                userIdInput = id
                                showUserIds = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.padding(8.dp))

            if (isUserIdError) {
                Text(
                    text = "Invalid User ID",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(2.dp)
                )
                Spacer(modifier = Modifier.padding(4.dp))
            }

            // Phone number
            OutlinedTextField(
                label = {
                    Text(
                        text = "Phone Number",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                value = phoneNoInput,
                onValueChange = {
                    phoneNoInput = it
                    isPhoneNoError = !isValidPhoneNo(phoneNoInput)
                },
                isError = isPhoneNoError,
                placeholder = { Text(text = "Enter your number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.padding(8.dp))
            if (isPhoneNoError) {
                Text(
                    text = "Phone number cannot be empty.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(2.dp)
                )
            }
            Spacer(modifier = Modifier.padding(2.dp))
            if (isIncorrectPhoneNumber) {
                Text(
                    text = "Incorrect phone number.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(2.dp)
                )
            }

            // Name
            OutlinedTextField(
                label = {
                    Text(
                        text = "Name",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                value = nameInput,
                onValueChange = {
                    nameInput = it
                    isNameError = nameInput.isEmpty()
                },
                isError = isNameError,
                placeholder = { Text(text = "Enter your name") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.padding(8.dp))
            if (isNameError) {
                Text(
                    text = "Name cannot be empty.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(2.dp)
                )
            }

            // Password
            OutlinedTextField(
                label = {
                    Text(
                        text = "Password",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                value = passwordInput,
                onValueChange = {
                    passwordInput = it
                    isPasswordError = !isValidPassword(passwordInput)
                },
                isError = isPasswordError,
                placeholder = { Text(text = "Enter your password") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(), // Hide password
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.padding(8.dp))
            if (isPasswordError) {
                Text(
                    text = "Password must be at least 5 characters long.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(2.dp)
                )
                Spacer(modifier = Modifier.padding(4.dp))
            }

            // Confirm password
            OutlinedTextField(
                label = {
                    Text(
                        text = "Confirm Password",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                value = confirmPasswordInput,
                onValueChange = {
                    confirmPasswordInput = it
                    isConfirmPasswordError = passwordInput != confirmPasswordInput
                },
                isError = isConfirmPasswordError,
                placeholder = { Text(text = "Enter your password again") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(), // Hide password
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.padding(8.dp))
            if (isConfirmPasswordError) {
                Text(
                    text = "Passwords do not match.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(2.dp)
                )
                Spacer(modifier = Modifier.padding(4.dp))
            }
            Spacer(modifier = Modifier.padding(8.dp))

            if (isInvalidId) {
                Text(
                    text = "Invalid User ID.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(2.dp)
                )
                Spacer(modifier = Modifier.padding(4.dp))
            }
            if (isPreviouslyRegistered) {
                Text(
                    text = "You have already registered.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(2.dp)
                )
                Spacer(modifier = Modifier.padding(4.dp))
            }

            Text(
                text = stringResource(R.string.login_note)
            )
            Spacer(modifier = Modifier.padding(8.dp))

            // Register
            Button(
                onClick = {
                    var isValidRegistration = true

                    // Check for empty inputs
                    if (
                        userIdInput == "" ||
                        !isValidPhoneNo(phoneNoInput) ||
                        nameInput == "" ||
                        !isValidPassword(passwordInput) ||
                        confirmPasswordInput != passwordInput
                    ) {
                        Toast.makeText(
                            context,
                            "One or more fields are incorrect.",
                            Toast.LENGTH_LONG
                        ).show()
                        isValidRegistration = false
                    }

                    val existingUser = allUsers.find { it.userId == userIdInput }
                    if (existingUser == null) {
                        isInvalidId = true
                        isValidRegistration = false
                    } else {
                        if (existingUser.password != null) {
                            isPreviouslyRegistered = true
                            isValidRegistration = false
                        }
                        if (existingUser.phoneNumber != phoneNoInput) {
                            isIncorrectPhoneNumber = true
                            isValidRegistration = false
                        }
                    }

                    if (existingUser != null && isValidRegistration) {
                        // Update user in database
                        val updatedUser = existingUser.copy(
                            password = passwordInput,
                            name = nameInput
                        )
                        patientViewModel.updateUser(updatedUser)
                        navController.navigate("login") {
                            popUpTo("registration") { inclusive = true }
                        }
                        Toast.makeText(context, "Successfully created account.", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Could not register account.", Toast.LENGTH_LONG).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Register")
            }

            Spacer(modifier = Modifier.padding(8.dp))

            // Back to login
            OutlinedButton(
                onClick = {
                    navController.navigate("login") {
                        popUpTo("registration") { inclusive = true }
                    }
                },
                colors = ButtonDefaults.outlinedButtonColors(
                    Color.Transparent
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Return to Login")
            }
        }
    }
}

fun isValidPhoneNo(phoneNo: String): Boolean {
    return (phoneNo.length == 11 && phoneNo.startsWith("61"))
}

fun isValidPassword(password: String): Boolean {
    return (password.length == 5)
}