package com.fit2081.lai_32238436_nutritrack.views

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.fit2081.lai_32238436_nutritrack.Auth
import com.fit2081.lai_32238436_nutritrack.components.BottomMenuBar
import com.fit2081.lai_32238436_nutritrack.entities.Patient
import com.fit2081.lai_32238436_nutritrack.viewmodels.PatientViewModel

@Composable
fun InsightsScreen(
        navController: NavHostController,
        patientViewModel: PatientViewModel
    ) {
//    LaunchedEffect(Unit) {
//        patientViewModel.getUserById(Auth.getId() ?: "")
//    }

    val context = LocalContext.current
    val userById = patientViewModel.currUser

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BottomMenuBar(navController) }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Insights: Food Score",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.padding(8.dp))

            // Score for each category
            ScoreSliders(userById)
            Spacer(modifier = Modifier.padding(8.dp))

            // Total food quality score
            Text(
                text = "Total Food Quality Score",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.padding(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Slider(
                    value = userById?.heifaTotalScore?.toFloatOrNull() ?: 0f,
                    onValueChange = {},
                    valueRange = 1f..100f,
                    steps = 5,
                    modifier = Modifier.fillMaxWidth(0.75f)
                )
                Text(
                    text = "${userById?.heifaTotalScore?.toFloatOrNull() ?: 0f}/100",
                )
            }
            Spacer(modifier = Modifier.padding(8.dp))

            // Buttons
            IconButton(
                onClick = {
                    val textToShare = "Hey! I just got a HEIFA score of ${userById?.heifaTotalScore}!"
                    val shareIntent = Intent(Intent.ACTION_SEND)
                    shareIntent.type = "text/plain"
                    shareIntent.putExtra(Intent.EXTRA_TEXT, textToShare)
                    context.startActivity(Intent.createChooser(shareIntent, "Share text via"))
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share")
                    Spacer(modifier = Modifier.padding(6.dp))
                    Text("Share with someone")
                }
            }
            IconButton(
                onClick = { navController.navigate("nutricoach") }, // Go to nutricoach screen
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Star, contentDescription = "Star")
                    Spacer(modifier = Modifier.padding(6.dp))
                    Text("Improve my diet!")
                }
            }
        }
    }

}

@Composable
fun ScoreSliders(user: Patient?) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            CategorySlider(
                label = "Vegetables",
                sliderValue = user?.vegetablesHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Fruits",
                sliderValue = user?.fruitHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Grains & Cereals",
                sliderValue = user?.grainsAndCerealsHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Whole Grains",
                sliderValue = user?.wholeGrainsHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Meat & Alternatives",
                sliderValue = user?.meatAndAlternativesHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Dairy",
                sliderValue = user?.dairyAndAlternativesHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Water",
                sliderValue = user?.waterHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Unsaturated Fats",
                sliderValue = user?.unsaturatedFatHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Sodium",
                sliderValue = user?.sodiumHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Sugar",
                sliderValue = user?.sugarHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Alcohol",
                sliderValue = user?.alcoholHeifaScore?.toFloat()
            )
            CategorySlider(
                label = "Discretionary Foods",
                sliderValue = user?.discretionaryHeifaScore?.toFloat()
            )
        }
}

@Composable
fun CategorySlider(label: String, sliderValue: Float?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(3f)
        )
        Slider(
            value = sliderValue ?: 0.0f,
            onValueChange = {},
            valueRange = 0f..10f,
            steps = 5,
            modifier = Modifier.weight(5f)
        )
        Text(
            text = "${sliderValue ?: "?"}/10",
            modifier = Modifier.weight(2f)
        )
    }
}