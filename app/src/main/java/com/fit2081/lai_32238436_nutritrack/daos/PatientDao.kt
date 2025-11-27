package com.fit2081.lai_32238436_nutritrack.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.fit2081.lai_32238436_nutritrack.entities.Patient
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {
    @Query("SELECT * FROM patient")
    fun getAllUsers(): Flow<List<Patient>>

    @Query("SELECT * FROM patient WHERE userId = :userId")
    suspend fun getUserById(userId: String): Patient?

    @Query("SELECT AVG(CAST(heifaTotalScore AS REAL)) FROM patient WHERE sex = 'Male'")
    fun getUserAverageHEIFAMale(): Flow<Double?>

    @Query("SELECT AVG(CAST(heifaTotalScore AS REAL)) FROM patient WHERE sex = 'Female'")
    fun getUserAverageHEIFAFemale(): Flow<Double?>

    @Insert
    suspend fun insertUser(patient: Patient): Long

    @Insert
    suspend fun insertAllUsers(patients: List<Patient>)

    @Update
    suspend fun updateUser(patient: Patient)

    @Delete
    suspend fun deleteUser(patient: Patient)
}