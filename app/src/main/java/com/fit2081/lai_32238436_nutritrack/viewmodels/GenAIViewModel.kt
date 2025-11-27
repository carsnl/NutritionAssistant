package com.fit2081.lai_32238436_nutritrack.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fit2081.lai_32238436_nutritrack.states.AITipState
import com.fit2081.lai_32238436_nutritrack.states.MessageState
import com.fit2081.lai_32238436_nutritrack.BuildConfig
import com.fit2081.lai_32238436_nutritrack.states.PatternState
import com.fit2081.lai_32238436_nutritrack.entities.AITip
import com.fit2081.lai_32238436_nutritrack.entities.FoodIntake
import com.fit2081.lai_32238436_nutritrack.entities.Patient
import com.fit2081.lai_32238436_nutritrack.repositories.AITipRepository
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log

class GenAIViewModel(context: Context) : ViewModel() {
    private val repository: AITipRepository = AITipRepository(context)

    // All AI tips for patient
    private val _AITips = MutableStateFlow<List<AITip>>(emptyList())
    val aiTips: StateFlow<List<AITip>?> = _AITips
    private val _aiTipState: MutableStateFlow<AITipState> = MutableStateFlow(AITipState.Initial)
    val aiTipState: StateFlow<AITipState> = _aiTipState.asStateFlow()

    // Data pattern (Clinician)
    private val _pattern = MutableStateFlow<List<String>>(emptyList())
    val pattern: StateFlow<List<String>> = _pattern
    private val _patternState: MutableStateFlow<PatternState> = MutableStateFlow(PatternState.Initial)
    val patternState: StateFlow<PatternState> = _patternState.asStateFlow()

    // Motivational message (AI)
    private val _message = MutableStateFlow<String>("")
    val message: StateFlow<String> = _message
    private val _messageState: MutableStateFlow<MessageState> = MutableStateFlow(MessageState.Initial)
    val messageState: StateFlow<MessageState> = _messageState.asStateFlow()

    // Base prompt for motivational message
    val prompt = "Generate a short encouraging message to help someone improve their fruit intake."

    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.apiKey
    )

    fun getMotivationalMessage(user: Patient, foodIntake: FoodIntake) {
        _messageState.value = MessageState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val gson = Gson()
            val userAsJson = gson.toJson(user) // Include user data
            val foodIntakeAsJson = gson.toJson(foodIntake) // Include user food intake
            val promptWithUserAndIntake = prompt +
                    "Tailor your advice specifically based on the food intake of this person: ${userAsJson}" +
                    "And also the type of foods that they take: ${foodIntakeAsJson}"

            try {
                val res = model.generateContent(
                    content {
                        text(promptWithUserAndIntake)
                    }
                )
                res.text?.let { outputContent ->
                    if (user != null) {
                        _messageState.value = MessageState.Success(outputContent)
                        _message.value = outputContent
                        repository.insertTip(user.userId, prompt, outputContent)
                    } else {
                        _messageState.value = MessageState.Error("No login found.")
                    }
                }
            } catch (e: Exception) {
                _messageState.value = MessageState.Error(e.localizedMessage ?: "")
            }
        }
    }

    fun sendPromptDataPattern(allUsers: List<Patient>) {
        val gson = Gson()
        val allUsersAsJson = gson.toJson(allUsers)
        val prompt = "The JSON provides information about all clinical patients: \n${allUsersAsJson}\n" +
                "Find me three patterns from the data. Provide the three patterns as one continuous paragraph, delimited by ';'"

        viewModelScope.launch(Dispatchers.IO) {
            _patternState.value = PatternState.Loading
            try {
                val res = model.generateContent(
                    content {
                        text(prompt)
                    }
                )
                res.text?.let { outputContent ->
                    try {
                        val result = outputContent.split(";")
                        val patterns: List<String> = result
                        _pattern.value = patterns
                        _patternState.value = PatternState.Success(outputContent)
                    } catch(_: Exception) {
                        _patternState.value = PatternState.Error("Failed to get a response.")
                    }
                }
            } catch (e: Exception) {
                _patternState.value = PatternState.Error(e.localizedMessage ?: "")
            }
        }
    }

    fun getAllTipsForPatient(user: Patient?) {
        viewModelScope.launch(Dispatchers.IO) {
            _aiTipState.value = AITipState.Loading
            try {
                if (user != null) {
                    val res = repository.getAllTips(user.userId)
                    res.collect { tips ->
                        _AITips.value = tips
                        _aiTipState.value = AITipState.Success(tips)
                    }
                } else {
                    _aiTipState.value = AITipState.Error("No login found.")
                }
            } catch (e: Exception) {
                _aiTipState.value = AITipState.Error(e.localizedMessage ?: "")
            }
        }
    }

    // Reset motivational AI message shown
    fun reset() {
        _message.value = ""
        _messageState.value = MessageState.Initial
    }

    class GenAiViewModelFactory(context : Context) : ViewModelProvider.Factory {
        private val context = context.applicationContext
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            GenAIViewModel(context) as T
    }
}