package com.fit2081.lai_32238436_nutritrack.views

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import com.fit2081.lai_32238436_nutritrack.Auth
import com.fit2081.lai_32238436_nutritrack.components.BottomMenuBar
import com.fit2081.lai_32238436_nutritrack.viewmodels.GenAIViewModel
import com.fit2081.lai_32238436_nutritrack.viewmodels.PatientViewModel

@Composable
fun SettingsScreen(
    navController: NavHostController,
    patientViewModel: PatientViewModel,
    genAiViewModel: GenAIViewModel
) {
    val context = LocalContext.current
    val loginSp = context.getSharedPreferences("login", Context.MODE_PRIVATE) // For logout

    val patient = patientViewModel.currUser

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BottomMenuBar(navController) }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Patient info
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Account",
                        color = MaterialTheme.colorScheme.outline
                    )
                    PatientAttribute(Icons.Outlined.Person, patient?.name ?: "-", "Name")
                    PatientAttribute(Icons.Outlined.Phone, patient?.phoneNumber ?: "-", "Number")
                    PatientAttribute(Icons.Outlined.DateRange, patient?.userId ?: "-", "ID")
                }

                HorizontalDivider(modifier = Modifier.padding(16.dp))

                // Other settings
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Other Settings",
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Logout
                    SettingsButton(
                        Icons.AutoMirrored.Outlined.ExitToApp,
                        "Logout",
                        "Logout")
                        {
                            Auth.logout()
                            genAiViewModel.reset()
                            with (loginSp.edit()) {
                                putString("currentUserId", null) // Clear logged in user ID
                                apply()
                            }
                            navController.navigate("welcome") {
                                popUpTo(0) { inclusive = true } // Clear back stack
                            }
                        }
                    // Clinical login
                    SettingsButton(
                        Icons.Outlined.Person,
                        "Clinician Login",
                        "Clinician Login") { navController.navigate("clinician_login") }
                }
            }
        }
    }
}

// Helper function create patient attribute (e.g. name, ID) composable
@Composable
fun PatientAttribute(icon: ImageVector, value: String, contentDescription: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription)
            Spacer(modifier = Modifier.width(8.dp))
            Text(value)
        }
    }
}

// Helper function to create "Other settings" buttons
@Composable
fun SettingsButton(icon: ImageVector, label: String, contentDescription: String, handleClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .clickable { handleClick() },
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier
                .weight(5f)
        ) {
            Icon(icon, contentDescription)
            Spacer(modifier = Modifier.width(8.dp))
            Text(label)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = contentDescription
        )
    }
}