package com.fit2081.lai_32238436_nutritrack.views

import android.app.TimePickerDialog
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.fit2081.lai_32238436_nutritrack.Auth
import com.fit2081.lai_32238436_nutritrack.R
import com.fit2081.lai_32238436_nutritrack.entities.FoodIntake
import com.fit2081.lai_32238436_nutritrack.entities.Patient
import com.fit2081.lai_32238436_nutritrack.viewmodels.FoodIntakeViewModel
import com.fit2081.lai_32238436_nutritrack.viewmodels.PatientViewModel
import java.util.Calendar

data class Persona(
    val title: String,
    val description: String,
    val imageResId: Int
)

data class FoodCategory(
    val label: String,
    val checked: Boolean,
    val onCheckedChange: (checked: Boolean) -> Unit
)

data class Timing(
    val question: String,
    val time: MutableState<String>,
    val timePicker: TimePickerDialog
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionnaireScreen(
    navController: NavHostController,
    patientViewModel: PatientViewModel,
    foodIntakeViewModel: FoodIntakeViewModel
) {
    val context = LocalContext.current

    // Get current user
//    val spLogin = context.getSharedPreferences("login", Context.MODE_PRIVATE)
//    val currentUserId = spLogin.getString("currentUserId", "")
    val currUser = patientViewModel.currUser

    // ViewModel
    foodIntakeViewModel.getFoodIntakeByUserId(Auth.getId() ?: "")
    val foodIntake by foodIntakeViewModel.foodIntake.collectAsState()
    val foodIntakeState by foodIntakeViewModel.foodIntakeState.collectAsState()

    // Checkbox states
    var isFruitsChecked by remember { mutableStateOf(false) }
    var isVegetablesChecked by remember { mutableStateOf(false) }
    var isGrainsChecked by remember { mutableStateOf(false) }
    var isRedMeatChecked by remember { mutableStateOf(false) }
    var isSeafoodChecked by remember { mutableStateOf(false) }
    var isPoultryChecked by remember { mutableStateOf(false) }
    var isFishChecked by remember { mutableStateOf(false) }
    var isEggsChecked by remember { mutableStateOf(false) }
    var isNutsSeedsChecked by remember { mutableStateOf(false) }

    // Update based on database
    LaunchedEffect(foodIntake) {
        foodIntake?.let {
            isFruitsChecked = it.fruits
            isVegetablesChecked = it.vegetables
            isGrainsChecked = it.grains
            isRedMeatChecked = it.redMeat
            isSeafoodChecked = it.seafood
            isPoultryChecked = it.poultry
            isFishChecked = it.fish
            isEggsChecked = it.eggs
            isNutsSeedsChecked = it.nutsSeeds
        }
    }

    val foodCategories = listOf(
        FoodCategory("Fruits", isFruitsChecked) { isFruitsChecked = it },
        FoodCategory("Vegetables", isVegetablesChecked) { isVegetablesChecked = it },
        FoodCategory("Grains", isGrainsChecked) { isGrainsChecked = it },
        FoodCategory("Red Meat", isRedMeatChecked) { isRedMeatChecked = it },
        FoodCategory("Seafood", isSeafoodChecked) { isSeafoodChecked = it },
        FoodCategory("Poultry", isPoultryChecked) { isPoultryChecked = it },
        FoodCategory("Fish", isFishChecked) { isFishChecked = it },
        FoodCategory("Eggs", isEggsChecked) { isEggsChecked = it },
        FoodCategory("Nuts/Seeds", isNutsSeedsChecked) { isNutsSeedsChecked = it }
    )

    // Persona modals and dropdown
    var personaInput by remember { mutableStateOf("") }
    LaunchedEffect(foodIntake) {
        foodIntake?.let {
            personaInput = it.persona
        }
    }
    var showPersonas by remember { mutableStateOf(false) }
    var showPersonaModal by remember { mutableStateOf(false) }
    var selectedPersonaModal by remember { mutableStateOf<Persona?>(null) }
    var isPersonaError by remember { mutableStateOf(false) }
    val personas = listOf(
        Persona("Health Devotee", "I’m passionate about healthy eating & health plays a big part in my life. I use social media to follow active lifestyle personalities or get new recipes/exercise ideas. I may even buy superfoods or follow a particular type of diet. I like to think I am super healthy.", R.drawable.persona_1),
        Persona("Mindful Eater", "I’m health-conscious and being healthy and eating healthy is important to me. Although health means different things to different people, I make conscious lifestyle decisions about eating based on what I believe healthy means. I look for new recipes and healthy eating information on social media.", R.drawable.persona_2),
        Persona("Wellness Striver", "I aspire to be healthy (but struggle sometimes). Healthy eating is hard work! I’ve tried to improve my diet, but always find things that make it difficult to stick with the changes. Sometimes I notice recipe ideas or healthy eating hacks, and if it seems easy enough, I’ll give it a go.", R.drawable.persona_3),
        Persona("Balance Seeker", "I try and live a balanced lifestyle, and I think that all foods are okay in moderation. I shouldn’t have to feel guilty about eating a piece of cake now and again. I get all sorts of inspiration from social media like finding out about new restaurants, fun recipes and sometimes healthy eating tips.", R.drawable.persona_4),
        Persona("Health Procrastinator", "I’m contemplating healthy eating but it’s not a priority for me right now. I know the basics about what it means to be healthy, but it doesn’t seem relevant to me right now. I have taken a few steps to be healthier but I am not motivated to make it a high priority because I have too many other things going on in my life.", R.drawable.persona_5),
        Persona("Food Carefree", "I’m not bothered about healthy eating. I don’t really see the point and I don’t think about it. I don’t really notice healthy eating tips or recipes and I don’t care what I eat.", R.drawable.persona_6)
    )

    // Time pickers
    val timeBiggestMeal = remember { mutableStateOf("00:00") }
    val timeSleep = remember { mutableStateOf("00:00") }
    val timeWakeUp = remember { mutableStateOf("00:00") }
    LaunchedEffect(foodIntake) {
        foodIntake?.let {
            timeBiggestMeal.value = it.timeBiggestMeal
            timeSleep.value = it.timeSleep
            timeWakeUp.value = it.timeWakeUp
        }
    }

    val timePickerBiggestMeal = timePicker(timeBiggestMeal)
    val timePickerSleep = timePicker(timeSleep)
    val timePickerWakeUp = timePicker(timeWakeUp)
    val timings = listOf(
        Timing(
            "What time of day approx. do you normally eat your biggest meal?",
            timeBiggestMeal,
            timePickerBiggestMeal
        ),
        Timing(
            "What time of day approx. do you go to sleep at night?",
            timeSleep,
            timePickerSleep
        ),
        Timing(
            "What time of day approx. do you wake up in the morning?",
            timeWakeUp,
            timePickerWakeUp
        ),
    )

    Scaffold(
        topBar = { TopAppBar() },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = "Tick all the food categories you eat",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.padding(2.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(3), // 3 columns in a row
                modifier = Modifier.height(140.dp)
            ) {
                items(foodCategories.size) { i ->
                    CheckboxWithLabel(
                        label = foodCategories[i].label,
                        checked = foodCategories[i].checked,
                        onCheckedChange = foodCategories[i].onCheckedChange,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.padding(8.dp))

            // Persona
            Text(
                text = "Your Persona",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = "People can be broadly classified into 6 different types based on their eating preferences. Click on each button below to find out the different types, and select the type that best fits you!"
            )
            Spacer(modifier = Modifier.padding(2.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3), // 3 columns in a row
                modifier = Modifier.weight(1f)
            ) {
                items(personas.size) { i ->
                    Button(
                        onClick = {
                            selectedPersonaModal = personas[i]
                            showPersonaModal = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Text(
                            text = personas[i].title,
                            fontSize = 10.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.padding(2.dp))

            Text(
                text = "Which persona best fits you?",
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.padding(2.dp))
            ExposedDropdownMenuBox(
                expanded = showPersonas,
                onExpandedChange = { showPersonas = it }
            ) {
                OutlinedTextField(
                    value = personaInput,
                    onValueChange = {
                        personaInput = it
                        isPersonaError = personaInput == ""
                        showPersonas = false
                    },
                    readOnly = true,
                    placeholder = { Text("Select option") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showPersonas) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryEditable, true)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = showPersonas,
                    onDismissRequest = { showPersonas = false }
                ) {
                    personas.forEach {persona ->
                        DropdownMenuItem(
                            text = { Text(persona.title) },
                            onClick = {
                                personaInput = persona.title
                                showPersonaModal = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.padding(8.dp))
            if (isPersonaError) {
                Text(
                    text = "Please fill in your persona",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Start)
                )
            }
            if (showPersonaModal) {
                PersonaModal(selectedPersonaModal!!) { showPersonaModal = false }
            }

            // Timing
            Text(
                text = "Timings",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.padding(2.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                timings.forEach { time ->
                    TimePickerWithQuestion(
                        question = time.question,
                        time = time.time,
                        timePicker = time.timePicker
                    )
                }
            }
            Spacer(modifier = Modifier.padding(8.dp))

            Button(
                onClick = {
                    // Assuming only persona needs to be selected for form to be considered valid
                    if (personaInput == "") {
                        Toast.makeText(context, "Failed to save", Toast.LENGTH_LONG).show()
                        isPersonaError = true
                    } else {
                        // Assign states to each FoodIntake attribute, then insert into database.
                        if (currUser != null) {
                            val newFoodIntake = FoodIntake(
                                version = if (foodIntake == null) 1 else foodIntake!!.version + 1,
                                userId = currUser.userId,
                                fruits = isFruitsChecked,
                                vegetables = isVegetablesChecked,
                                grains = isGrainsChecked,
                                redMeat = isRedMeatChecked,
                                seafood = isSeafoodChecked,
                                poultry = isPoultryChecked,
                                fish = isFishChecked,
                                eggs = isEggsChecked,
                                nutsSeeds = isNutsSeedsChecked,
                                persona = personaInput,
                                timeBiggestMeal = timeBiggestMeal.value,
                                timeSleep = timeSleep.value,
                                timeWakeUp = timeWakeUp.value
                            )
                            if (foodIntake == null) {
                                // First time
                                foodIntakeViewModel.insertFoodIntake(newFoodIntake)
                            } else {
                                // Not first time, so update instead
                                foodIntakeViewModel.updateFoodIntake(newFoodIntake)
                            }
                            foodIntakeViewModel.getFoodIntakeByUserId(Auth.getId() ?: "") // Update
                            Toast.makeText(context, "Questionnaire saved", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Failed to save questionnaire", Toast.LENGTH_LONG).show()
                        }
                        navController.navigate("home")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }

}

@Composable
fun timePicker(time: MutableState<String>): TimePickerDialog {
    val calendar = Calendar.getInstance()

    val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
    val currentMinute = calendar.get(Calendar.MINUTE)

    return TimePickerDialog(
        LocalContext.current,
        {
             _, hour: Int, minute: Int ->
                time.value = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
        }, currentHour, currentMinute, false
    )
}

@Composable
fun PersonaModal(persona: Persona, dismissModal: () -> Unit) {
    AlertDialog(
        onDismissRequest = dismissModal,
        title = { Text(persona.title) },
        text = {
            Column {
                Image(
                    painter = painterResource(id = persona.imageResId),
                    contentDescription = persona.title
                )
                Spacer(modifier = Modifier.padding(4.dp))
                Text(persona.description)
            }

        },
        confirmButton = {},
        dismissButton = {
            Button(
                onClick = dismissModal,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Dismiss")
            }
        }
    )
}

@Composable
fun CheckboxWithLabel(label: String, checked: Boolean, onCheckedChange: (change: Boolean) -> Unit, modifier: Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically, modifier = modifier
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier
                .size(20.dp) // Remove default padding
        )
        Text(
            text = label,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
fun TimePickerWithQuestion(question: String, time: MutableState<String>, timePicker: TimePickerDialog) {
    Row {
        Text(
            text = question,
            modifier = Modifier.weight(2f)
        )
        IconButton(
            onClick = { timePicker.show() },
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ),
            modifier = Modifier.weight(1f)
        ) {
//            Text(time.value)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.DateRange, contentDescription = "Time")
                Spacer(modifier = Modifier.padding(6.dp))
                Text(time.value)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar() {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val onBackPressedDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.White,
            titleContentColor = Color.Black
        ),
        title = { Text("Food Intake Questionnaire") },
        navigationIcon = {
            IconButton(
                onClick = {
                onBackPressedDispatcher?.onBackPressed()
            },
                ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back")
            }
        },
        scrollBehavior = scrollBehavior
    )
}