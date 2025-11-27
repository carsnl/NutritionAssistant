package com.fit2081.lai_32238436_nutritrack.states

import com.fit2081.lai_32238436_nutritrack.entities.AITip

// Legal states of all AI tips (Show all tips)
sealed interface AITipState {
    object Initial: AITipState
    object Loading: AITipState
    data class Success(val tips: List<AITip>): AITipState
    data class Error(val errorMessage: String): AITipState
}