package com.fit2081.lai_32238436_nutritrack.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fit2081.lai_32238436_nutritrack.daos.AITipDao
import com.fit2081.lai_32238436_nutritrack.daos.FoodIntakeDao
import com.fit2081.lai_32238436_nutritrack.daos.PatientDao
import com.fit2081.lai_32238436_nutritrack.entities.AITip
import com.fit2081.lai_32238436_nutritrack.entities.FoodIntake
import com.fit2081.lai_32238436_nutritrack.entities.Patient

@Database(
    entities = [Patient::class, FoodIntake::class, AITip::class],
    version = 8
)
abstract class NutricoachDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun aiTipDao(): AITipDao
    abstract fun foodIntakeDao(): FoodIntakeDao

    companion object {
        @Volatile
        private var INSTANCE: NutricoachDatabase ? = null

        fun getDatabase(context: Context): NutricoachDatabase  {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NutricoachDatabase::class.java,
                    "fitness_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}