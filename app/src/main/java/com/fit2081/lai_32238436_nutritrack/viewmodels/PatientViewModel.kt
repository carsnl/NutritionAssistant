package com.fit2081.lai_32238436_nutritrack.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fit2081.lai_32238436_nutritrack.Auth
import com.fit2081.lai_32238436_nutritrack.states.PatientState
import com.fit2081.lai_32238436_nutritrack.entities.Patient
import com.fit2081.lai_32238436_nutritrack.repositories.PatientRepository
import com.fit2081.lai_32238436_nutritrack.utils.getAllUsers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class PatientViewModel(context: Context) : ViewModel() {
    private val repository: PatientRepository = PatientRepository(context)

    // Get previously logged in user
    val sp = context.getSharedPreferences("login", Context.MODE_PRIVATE)
    val currentUserId = sp.getString("currentUserId", null)

    // All users
    private val _allUsers = MutableStateFlow<List<Patient>>(emptyList())
    var allUsers: StateFlow<List<Patient>> = _allUsers.asStateFlow()

    // Currently logged in user
    var currUser: Patient? = null
        private set

    // Average male HEIFA
    private val _avgHeifaMale = MutableStateFlow<String?>(null)
    val avgHeifaMale: StateFlow<String?> = _avgHeifaMale.asStateFlow()

    // Average female HEIFA
    private val _avgHeifaFemale = MutableStateFlow<String?>(null)
    val avgHeifaFemale: StateFlow<String?> = _avgHeifaFemale.asStateFlow()

    // User fruit score
    private val _isFruitOptimal = MutableStateFlow<Boolean>(false)
    val isFruitOptimal: StateFlow<Boolean> = _isFruitOptimal.asStateFlow()

    init {
        // If a user was previously logged in, get their data from DB
        runBlocking {
            if (currentUserId != null) {
                getUserById(currentUserId)
                Auth.login(currentUserId)
            }
        }

        // Initialise all users
        viewModelScope.launch(Dispatchers.IO) {
            repository.allUsers.collect {allUsers ->
                _allUsers.value = allUsers
                if (allUsers.isEmpty()) {
                    initUsers(context) // Assume no users in DB means first time launching
                }
            }

        }
    }

    fun initUsers(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val allUsers = getAllUsers(context)
            repository.insertAllUsers(allUsers)
        }
    }

    suspend fun getUserById(userId: String) {
        currUser = repository.getUserById(userId)
    }

    fun getAverageHeifaMales() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAverageHeifaMales().collect { avg ->
                _avgHeifaMale.value = avg.toString()
            }
        }
    }

    fun getAverageHeifaFemales() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAverageHeifaFemales().collect { avg ->
                _avgHeifaFemale.value = avg.toString()
            }
        }
    }

    fun updateUser(patient: Patient) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateUser(patient)
        }
    }

    fun isUserFruitOptimal() {
        // Get serving size and variation score
        val serveSize = currUser?.fruitServeSize?.toDoubleOrNull() ?: 0.0
        val variationScore = currUser?.fruitVariationScore?.toDoubleOrNull() ?: 0.0

        // Validation: calculate total serving size and no. varieties manually from columns
        val fruits = listOf(
            currUser?.fruitPome?.toDoubleOrNull() ?: 0.0,
            currUser?.fruitTropicalAndSubtropical?.toDoubleOrNull() ?: 0.0,
            currUser?.fruitBerry?.toDoubleOrNull() ?: 0.0,
            currUser?.fruitStone?.toDoubleOrNull() ?: 0.0,
            currUser?.fruitCitrus?.toDoubleOrNull() ?: 0.0,
            currUser?.fruitOther?.toDoubleOrNull() ?: 0.0
        )
        val sumServeSize = fruits.sumOf { it } // Sum serving across all fruits
        val noVariety = fruits.count { it != 0.0 } // No. of varieties >= 0

        // Determine if optimal
        if (serveSize >= 2.0 && variationScore == 5.0 && sumServeSize >= 2.0 && noVariety >= 2.0) {
            _isFruitOptimal.value = true
        } else {
            _isFruitOptimal.value = false
        }
    }

    class PatientViewModelFactory(context : Context) : ViewModelProvider.Factory {
        private val context = context.applicationContext
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PatientViewModel(context) as T
    }
}