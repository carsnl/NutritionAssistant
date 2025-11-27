package com.fit2081.lai_32238436_nutritrack.states

// Legal states when getting data patterns
sealed interface PatternState {
    object Initial: PatternState
    object Loading: PatternState
    data class Success(val response: String): PatternState
    data class Error(val errorMessage: String): PatternState
}