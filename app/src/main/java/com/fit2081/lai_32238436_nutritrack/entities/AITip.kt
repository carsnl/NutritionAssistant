package com.fit2081.lai_32238436_nutritrack.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_tips")
data class AITip(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val prompt: String,
    val response: String
)