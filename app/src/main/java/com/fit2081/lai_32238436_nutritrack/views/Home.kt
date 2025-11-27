package com.fit2081.lai_32238436_nutritrack.views

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.fit2081.lai_32238436_nutritrack.R
import com.fit2081.lai_32238436_nutritrack.components.BottomMenuBar
import com.fit2081.lai_32238436_nutritrack.viewmodels.PatientViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    patientViewModel: PatientViewModel
) {
    val currUser = patientViewModel.currUser

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BottomMenuBar(navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).padding(20.dp).fillMaxSize().verticalScroll(rememberScrollState())
        ) {
            // Welcome message
            Column {
                Text(
                    text = "Hello,",
                    fontSize = 18.sp,
                    color = Color.Gray
                )
                Text(
                    text = currUser?.name ?: "-",
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                )
            }
            Spacer(modifier = Modifier.padding(8.dp))

            // Edit questionnaire
            Row {
                Text(
                    text = "You've already filled in your Food Intake Questionnaire, but you can change details here:",
                    modifier = Modifier.weight(3f)
                )
                IconButton(
                    onClick = {
                        navController.navigate("questionnaire")
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit")
                        Spacer(modifier = Modifier.padding(6.dp))
                        Text("Edit")
                    }
                }
            }
            Spacer(modifier = Modifier.padding(8.dp))

            Image(
                painter = painterResource(id = R.drawable.food),
                contentDescription = "Food",
                modifier = Modifier
                    .size(200.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.padding(8.dp))

            // Score
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "My Score",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
                Row(
                    modifier = Modifier.clickable {
                        navController.navigate("insights")
                    }
                ) {
                    Text(
                        text = "See all scores",
                        color = Color.Gray
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = "Right arrow",
                        tint = Color.Gray
                    )
                }
            }
            Spacer(modifier = Modifier.padding(4.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = "Up arrow",
                        modifier = Modifier
                            .rotate(-90f) // Point up
                            .size(28.dp)
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = "Your Food Quality score",
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = if (currUser != null) {
                        "${currUser.heifaTotalScore}/100"
                    } else {
                        "?/100"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.padding(8.dp))

            HorizontalDivider()
            Spacer(modifier = Modifier.padding(8.dp))

            Column {
                Text(
                    text = "What is the Food Quality Score?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.padding(2.dp))
                Text(
                    text = "Your Food Quality Score provides a snapshot of how well your eating patterns align with established food guidelines, helping you identify both strengths and opportunities for improvement in your diet.\n\nThis personalised measurement considers various food groups including vegetables, fruits, whole grains, and proteins to give you practical insights for making healtheir food choices."
                )
            }
        }
    }

}