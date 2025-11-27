package com.fit2081.lai_32238436_nutritrack

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fit2081.lai_32238436_nutritrack.viewmodels.PatientViewModel
import com.fit2081.lai_32238436_nutritrack.theme.Lai_32238436_nutritrackTheme
import com.fit2081.lai_32238436_nutritrack.viewmodels.FoodIntakeViewModel
import com.fit2081.lai_32238436_nutritrack.viewmodels.FruityViewModel
import com.fit2081.lai_32238436_nutritrack.viewmodels.GenAIViewModel
import com.fit2081.lai_32238436_nutritrack.views.AdminDashboardScreen
import com.fit2081.lai_32238436_nutritrack.views.AdminLoginScreen
import com.fit2081.lai_32238436_nutritrack.views.HomeScreen
import com.fit2081.lai_32238436_nutritrack.views.InsightsScreen
import com.fit2081.lai_32238436_nutritrack.views.LoginScreen
import com.fit2081.lai_32238436_nutritrack.views.NutricoachScreen
import com.fit2081.lai_32238436_nutritrack.views.QuestionnaireScreen
import com.fit2081.lai_32238436_nutritrack.views.RegisterScreen
import com.fit2081.lai_32238436_nutritrack.views.SettingsScreen
import com.fit2081.lai_32238436_nutritrack.views.WelcomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create ViewModels
        val patientViewModel: PatientViewModel = ViewModelProvider(
            this, PatientViewModel.PatientViewModelFactory(this@MainActivity)
        )[PatientViewModel::class.java]

        val foodIntakeViewModel: FoodIntakeViewModel = ViewModelProvider(
            this, FoodIntakeViewModel.FoodIntakeViewModelFactory(this@MainActivity)
        )[FoodIntakeViewModel::class.java]

        val genAIViewModel: GenAIViewModel = ViewModelProvider(
            this, GenAIViewModel.GenAiViewModelFactory(this@MainActivity)
        )[GenAIViewModel::class.java]

        val fruityViewModel: FruityViewModel = ViewModelProvider(
            this, FruityViewModel.FruityViewModelFactory()
        )[FruityViewModel::class.java]

        setContent {
            Lai_32238436_nutritrackTheme {
                val navHostController = rememberNavController()
                MainScreen(navHostController, patientViewModel, foodIntakeViewModel, genAIViewModel, fruityViewModel)
            }
        }
    }
}

@Composable
fun MainScreen(
    navController: NavHostController,
    patientViewModel: PatientViewModel,
    foodIntakeViewModel: FoodIntakeViewModel,
    genAIViewModel: GenAIViewModel,
    fruityViewModel: FruityViewModel
) {
    val context = LocalContext.current

    // Check if a user was logged in
    val loginSp = context.getSharedPreferences("login", Context.MODE_PRIVATE)
    val currentUserId = loginSp.getString("currentUserId", null)
    val startDest = if (currentUserId != null) "home" else "welcome" // Then set startDestination accordingly

    Scaffold(
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = startDest,
            ) {
                composable("welcome") {
                    WelcomeScreen(navController)
                }
                composable("login") {
                    LoginScreen(navController, patientViewModel)
                }
                composable("register") {
                    RegisterScreen(navController, patientViewModel)
                }
                composable("questionnaire") {
                    QuestionnaireScreen(navController, patientViewModel, foodIntakeViewModel)
                }
                composable("home") {
                    HomeScreen(navController, patientViewModel)
                }
                composable("insights") {
                    InsightsScreen(navController, patientViewModel)
                }
                composable("nutricoach") {
                    NutricoachScreen(navController, patientViewModel, foodIntakeViewModel, genAIViewModel, fruityViewModel)
                }
                composable("settings") {
                    SettingsScreen(navController, patientViewModel, genAIViewModel)
                }
                composable("clinician_login") {
                    AdminLoginScreen(navController)
                }
                composable("clinician_dashboard") {
                    AdminDashboardScreen(navController, patientViewModel, genAIViewModel)
                }
            }
        }
    }
}