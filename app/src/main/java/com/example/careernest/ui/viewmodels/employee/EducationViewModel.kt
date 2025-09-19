package com.example.careernest.ui.viewmodels.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Education
import com.example.careernest.data.repository.FirebaseEducationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class EducationViewModel(
    private val userId: String,
    private val repository: FirebaseEducationRepository = FirebaseEducationRepository()
) : ViewModel() {

    init {
        loadEducationsFromFirestore()
    }

    private val _educationList = MutableStateFlow<List<Education>>(emptyList())
    val educationList: StateFlow<List<Education>> = _educationList.asStateFlow()

    fun getEducationById(id: String?): Education? {
        return _educationList.value.find { it.id == id }
    }

    fun addEducation(
        course: String,
        institution: String,
        finishDate: String,
        highlights: String
    ) {
        val newEducation = Education(
            id = UUID.randomUUID().toString(),
            degree = course, // Using degree field for courseOrQualification
            institution = institution,
            endYear = finishDate, // Using endYear field for expectedFinish
            department = highlights // Using department field for courseHighlights
        )
        viewModelScope.launch {
            repository.addEducation(userId, newEducation)
            loadEducationsFromFirestore()
        }
    }

    fun loadEducationsFromFirestore() {
        viewModelScope.launch {
            val educations = repository.getEducations(userId)
            _educationList.value = educations
        }
    }

    fun updateEducation(
        id: String,
        course: String,
        institution: String,
        finishDate: String,
        highlights: String
    ) {
        val updatedEducation = Education(
            id = id,
            degree = course, // Using degree field for courseOrQualification
            institution = institution,
            endYear = finishDate, // Using endYear field for expectedFinish
            department = highlights // Using department field for courseHighlights
        )
        viewModelScope.launch {
            repository.addEducation(userId, updatedEducation) // Overwrites the document in Firestore
            loadEducationsFromFirestore()
        }
    }

    fun deleteEducation(id: String) {
        viewModelScope.launch {
            repository.deleteEducation(userId, id)
            loadEducationsFromFirestore()
        }
    }
}