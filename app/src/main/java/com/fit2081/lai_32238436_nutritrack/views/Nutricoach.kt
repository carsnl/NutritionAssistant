package com.fit2081.lai_32238436_nutritrack.views

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.fit2081.lai_32238436_nutritrack.states.AITipState
import com.fit2081.lai_32238436_nutritrack.Auth
import com.fit2081.lai_32238436_nutritrack.states.MessageState
import com.fit2081.lai_32238436_nutritrack.components.BottomMenuBar
import com.fit2081.lai_32238436_nutritrack.viewmodels.FoodIntakeViewModel
import com.fit2081.lai_32238436_nutritrack.viewmodels.FruityViewModel
import com.fit2081.lai_32238436_nutritrack.viewmodels.GenAIViewModel
import com.fit2081.lai_32238436_nutritrack.viewmodels.PatientViewModel
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutricoachScreen(
    navController: NavHostController,
    patientViewModel: PatientViewModel,
    foodIntakeViewModel: FoodIntakeViewModel,
    genAIViewModel: GenAIViewModel,
    fruityViewModel: FruityViewModel
) {
    val context = LocalContext.current
    val userById = patientViewModel.currUser

    // Random int for picture (if user fruit score is optimal)
    val randId by rememberSaveable { mutableStateOf(Random.nextInt(1, 101)) }

    // Fruity API
    var fruitInput by rememberSaveable { mutableStateOf("") }
    var isFruitInputError by rememberSaveable { mutableStateOf(false) }
    val fruitResponse by fruityViewModel.fruit.collectAsState()
    val isLoading by fruityViewModel.isLoading.collectAsState()
    val isFruitError by fruityViewModel.isError.collectAsState()

    // Gen. AI
    val result by genAIViewModel.message.collectAsState()
    val uiState by genAIViewModel.messageState.collectAsState()

    // Show all AI tips
    var showTips by remember { mutableStateOf(false) }
    val aiTips by genAIViewModel.aiTips.collectAsState()
    val aiTipState by genAIViewModel.aiTipState.collectAsState()

    // Fruit score
    val isFruitOptimal by patientViewModel.isFruitOptimal.collectAsState()

    // Food intake
    val foodIntake by foodIntakeViewModel.foodIntake.collectAsState()

    LaunchedEffect(Unit) {
        patientViewModel.getUserById(Auth.getId() ?: "")
        patientViewModel.isUserFruitOptimal()
        foodIntakeViewModel.getFoodIntakeByUserId(Auth.getId() ?: "")
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        bottomBar = { BottomMenuBar(navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    genAIViewModel.getAllTipsForPatient(userById)
                    showTips = true
                },
                modifier = Modifier.padding(8.dp)
            ) {
                Text("Show All Tips")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            // Title
            Text(
                text = "NutriCoach",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Show random image if fruit optimal
            if (isFruitOptimal) {
                AsyncImage(
                    model = "https://picsum.photos/id/${randId}/300",
                    contentDescription = "Random picture",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .weight(1f)
                )
            } else {
                // Else allow user to search for fruit facts
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        // Search bar
                        OutlinedTextField(
                            value = fruitInput,
                            onValueChange = { fruitInput = it },
                            label = { Text(
                                "Fruit Name:",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ) },
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        // Search button
                        Button(
                            onClick = {
                                // Cannot be empty, can only contain letters
                                if (fruitInput != "" && fruitInput.all { it.isLetter() }) {
                                    isFruitInputError = false
                                    fruityViewModel.getFruit(fruitInput)
                                } else {
                                    isFruitInputError = true
                                }
                            }
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = "Details"
                            )
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text("Details")
                        }
                    }
                    if (isFruitInputError) {
                        Text(
                            "Fruit name cannot be empty, and should only contain alphabets.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))

                    if (isFruitError) {
                        Text(
                            text = "Cannot find fruit information.",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    } else {
                        Column {
                            FruitAttribute("Family", fruitResponse?.family ?: "-")
                            FruitAttribute("Calories", (fruitResponse?.nutritions?.calories ?: "-").toString())
                            FruitAttribute("Fat", (fruitResponse?.nutritions?.fat ?: "-").toString())
                            FruitAttribute("Sugar", (fruitResponse?.nutritions?.sugar ?: "-").toString())
                            FruitAttribute("Carbohydrates", (fruitResponse?.nutritions?.carbohydrates ?: "-").toString())
                            FruitAttribute("Protein", (fruitResponse?.nutritions?.protein ?: "-").toString())
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Gen AI
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // Get AI message
                Button(
                    onClick = {
                        if (userById != null && foodIntake != null) {
                            genAIViewModel.getMotivationalMessage(userById!!, foodIntake!!)
                        } else {
                            Toast.makeText(context, "Failed to get user", Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Outlined.Favorite,
                        contentDescription = "Details"
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text("Get Motivational Message (AI)")
                }
                Spacer(modifier = Modifier.height(6.dp))

                // Display AI message
                if (uiState is MessageState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    var textColor = MaterialTheme.colorScheme.onSurface

                    val scrollState = rememberScrollState()
                    Text(
                        text = result,
                        color = textColor,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(4.dp)
                            .verticalScroll(scrollState)
                    )

                }
                Spacer(modifier = Modifier.weight(1f))
            }

            if (showTips) {
                AlertDialog(
                    onDismissRequest = { showTips = false },
                    title = {
                        Text(text = "AI Tips")
                    },
                    text = {
                        if (aiTipState is AITipState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        } else if (aiTipState is AITipState.Error) {
                            Text(
                                text = "An error occured.",
                                color = MaterialTheme.colorScheme.error
                            )
                        } else if (aiTipState is AITipState.Success) {
                            aiTips?.let { tips ->
                                if (tips.isEmpty()) {
                                    Text("No AI tips to show.")
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.height(250.dp),
                                        userScrollEnabled = true
                                    ) {
                                        items(tips) { tip ->
                                            Card(
                                                modifier = Modifier.padding(4.dp)
                                            ) {
                                                Text(tip.response)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showTips = false }) {
                            Text("Done")
                        }
                    }
                )
            }
        }
    }
}

// Helper function to show an attribute of a fruit (e.g. carbohydrate)
@Composable
fun FruitAttribute(attribute: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(attribute)
        Text(value)
    }
}
