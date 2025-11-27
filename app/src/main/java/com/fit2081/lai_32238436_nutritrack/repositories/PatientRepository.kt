package com.fit2081.lai_32238436_nutritrack.repositories

import android.content.Context
import com.fit2081.lai_32238436_nutritrack.daos.PatientDao
import com.fit2081.lai_32238436_nutritrack.database.NutricoachDatabase
import com.fit2081.lai_32238436_nutritrack.entities.Patient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PatientRepository(context: Context) {
    private val dao = NutricoachDatabase.getDatabase(context).patientDao()

    val allUsers: Flow<List<Patient>> = dao.getAllUsers()

    suspend fun insertUser(patient: Patient): Long {
        return dao.insertUser(patient)
    }

    suspend fun insertAllUsers(patients: List<Patient>) {
        withContext(Dispatchers.IO) {
            dao.insertAllUsers(patients)
        }
    }

    suspend fun updateUser(patient: Patient) {
        withContext(Dispatchers.IO) {
            dao.updateUser(patient)
        }
    }

    suspend fun getUserById(id: String): Patient? {
        return withContext(Dispatchers.IO) {
            dao.getUserById(id)
        }
    }

    fun getAverageHeifaMales(): Flow<Double?> {
        return dao.getUserAverageHEIFAMale()
    }

    fun getAverageHeifaFemales(): Flow<Double?> {
        return dao.getUserAverageHEIFAFemale()
    }
}