package com.fit2081.lai_32238436_nutritrack

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

// Authentication manager - keeps track of userId of currently logged in user
object Auth {
    val _userId: MutableState<String?> = mutableStateOf(null)

    fun login(userId: String) {
        _userId.value = userId
    }

    fun logout() {
        _userId.value = null
    }

    fun getId(): String? {
        return _userId.value
    }
}