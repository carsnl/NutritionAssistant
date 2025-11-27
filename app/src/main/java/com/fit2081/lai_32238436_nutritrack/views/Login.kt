package com.fit2081.lai_32238436_nutritrack.views

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.navigation.NavHostController
import com.fit2081.lai_32238436_nutritrack.Auth
import com.fit2081.lai_32238436_nutritrack.R
import com.fit2081.lai_32238436_nutritrack.entities.Patient
import com.fit2081.lai_32238436_nutritrack.viewmodels.FoodIntakeViewModel
import com.fit2081.lai_32238436_nutritrack.viewmodels.PatientViewModel
import kotlinx.coroutines.runBlocking

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavHostController,
    patientViewModel: PatientViewModel
) {
    val context = LocalContext.current

    // States
    var userIdInput by rememberSaveable { mutableStateOf("") }
    var userIdIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var isUserIdError by rememberSaveable { mutableStateOf(false) }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var isPasswordError by rememberSaveable { mutableStateOf(false) }
    var showUserIds by rememberSaveable { mutableStateOf(false) }
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }

    // Get registered users (to show on user ID dropdown)
    val allUsers by patientViewModel.allUsers.collectAsState()
    val registeredUsers = allUsers.filter { it.password != null && it.name != null }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).padding(20.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Log in",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Spacer(modifier = Modifier.padding(16.dp))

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
                    label = { Text(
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
                    registeredUsers.forEachIndexed { index, user ->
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

            OutlinedTextField(
                label = { Text(
                    text = "Password",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                },
                value = passwordInput,
                onValueChange = {
                    passwordInput = it
                    isPasswordError = passwordInput == ""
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
                    text = "Cannot leave password empty.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(2.dp)
                )
                Spacer(modifier = Modifier.padding(8.dp))
            }

            Text(
                text = stringResource(R.string.login_note)
            )
            Spacer(modifier = Modifier.padding(8.dp))

            // Login
            Button(
                onClick = {
                    // Validation against DB
                    isLoggedIn = isAuthorised(userIdInput, passwordInput, patientViewModel)

                    if (isLoggedIn) {
                        // Remember currently logged in user
                        val appSp = context.getSharedPreferences("login", Context.MODE_PRIVATE)
                        with (appSp.edit()) {
                            putString("currentUserId", userIdInput)
                            apply()
                        }

                        Auth.login(userIdInput)

                        // Clear inputs
                        userIdInput = ""
                        passwordInput = ""

                        navController.navigate("questionnaire")
                    } else {
                        Toast.makeText(context, "Incorrect credentials", Toast.LENGTH_LONG).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Continue")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Register
            OutlinedButton(
                onClick = { navController.navigate("register") },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Register")
            }
        }
    }
}

// Helper function to validate login credentials against DB
fun isAuthorised(
    userId: String,
    password: String,
    patientViewModel: PatientViewModel
): Boolean {
    val currUser: Patient?
    runBlocking {
        patientViewModel.getUserById(userId)
        currUser = patientViewModel.currUser
    }
    if (currUser == null) return false
    if (currUser.password != password) return false
    return true
}