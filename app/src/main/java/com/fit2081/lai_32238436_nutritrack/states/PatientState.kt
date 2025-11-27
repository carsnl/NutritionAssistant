package com.fit2081.lai_32238436_nutritrack.states

import com.fit2081.lai_32238436_nutritrack.entities.Patient

// Legal states of Patient (when getting them by ID)
sealed interface PatientState {
    object Initial: PatientState
    object Loading: PatientState
    data class Success(val patient: Patient): PatientState
    data class Error(val errorMessage: String): PatientState
}