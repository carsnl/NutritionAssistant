package com.fit2081.lai_32238436_nutritrack.views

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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.fit2081.lai_32238436_nutritrack.states.PatternState
import com.fit2081.lai_32238436_nutritrack.components.BottomMenuBar
import com.fit2081.lai_32238436_nutritrack.viewmodels.GenAIViewModel
import com.fit2081.lai_32238436_nutritrack.viewmodels.PatientViewModel

@Composable
fun AdminDashboardScreen(
    navController: NavHostController,
    patientViewModel: PatientViewModel,
    genAIViewModel: GenAIViewModel
) {
    // Observe data from view models
    val allUsers by patientViewModel.allUsers.collectAsState()
    val avgHeifaMales by patientViewModel.avgHeifaMale.collectAsState()
    val avgHeifaFemales by patientViewModel.avgHeifaFemale.collectAsState()
    val patterns by genAIViewModel.pattern.collectAsState()
    val patternState by genAIViewModel.patternState.collectAsState()

    // Get average HEIFA on init
    LaunchedEffect(Unit) {
        patientViewModel.getAverageHeifaMales()
        patientViewModel.getAverageHeifaFemales()
    }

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
                "Clinician Dashboard",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Averages HEIFA
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text("Average HEIFA (Male)")
                Text(avgHeifaMales ?: "-")
            }
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text("Average HEIFA (Female)")
                Text(avgHeifaFemales ?: "-")
            }

            HorizontalDivider(modifier = Modifier.padding(16.dp))

            // Find data pattern
            Button(
                onClick = {
                    genAIViewModel.sendPromptDataPattern(allUsers)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = "Continue"
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Find Data Pattern")
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Display data patterns
            if (patternState is PatternState.Initial) {
                Text("Generated patterns show up here.")
            } else if (patternState is PatternState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else if (patternState is PatternState.Success) {
                patterns.forEachIndexed { _, pattern ->
                    Card(modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                    ) {
                        Text(
                            pattern.trim().replaceFirstChar { it.uppercaseChar() },
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            } else if (patternState is PatternState.Error) {
                Text(
                    "There was a problem with your request.",
                    color = MaterialTheme.colorScheme.error
                )
            }

        }
    }
}