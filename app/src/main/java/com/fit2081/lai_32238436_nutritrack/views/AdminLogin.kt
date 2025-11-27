package com.fit2081.lai_32238436_nutritrack.views

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.fit2081.lai_32238436_nutritrack.components.BottomMenuBar

@Composable
fun AdminLoginScreen(navController: NavHostController) {
    val KEY = "dollar-entry-apples"
    var context = LocalContext.current
    var keyInput by rememberSaveable { mutableStateOf("") } // Keep on configuration change
    var isKeyError by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BottomMenuBar(navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
        ) {
            Text(
                "Clinician Login",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // Input for key
            OutlinedTextField(
                label = { Text(
                    text = "Clinician Key",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold)
                },
                value = keyInput,
                onValueChange = {
                    keyInput = it
                },
                isError = isKeyError,
                placeholder = { Text(text = "Enter your key") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                visualTransformation = PasswordVisualTransformation(), // Hide key
                modifier = Modifier.fillMaxWidth()
            )
            if (isKeyError) {
                Text(
                    "Clinician Key cannot be empty",
                    color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Login as Clinician
            Button(
                onClick = {
                    if (keyInput == "") {
                        isKeyError = true
                    } else if (keyInput == KEY) {
                        isKeyError = false
                        keyInput = "" // Clear inputs
                        navController.navigate("clinician_dashboard")
                        Toast.makeText(context, "Login successful", Toast.LENGTH_LONG).show()
                    } else {
                        isKeyError = false
                        Toast.makeText(context, "Incorrect credentials", Toast.LENGTH_LONG).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.ExitToApp,
                    contentDescription = "Continue"
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Continue")
            }
        }
    }
}