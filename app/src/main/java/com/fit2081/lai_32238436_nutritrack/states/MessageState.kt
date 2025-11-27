package com.fit2081.lai_32238436_nutritrack.states

// Legal states of motivational AI messages
sealed interface MessageState {
    object Initial: MessageState
    object Loading: MessageState
    data class Success(val outputText: String): MessageState
    data class Error(val errorMessage: String): MessageState
}