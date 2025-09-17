package com.example.careernest.ui.viewmodels.employee

import androidx.lifecycle.ViewModel
import com.example.careernest.data.model.Education
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class EducationViewModel : ViewModel() {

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
            id = UUID.randomUUID().toString(), // Generate a unique ID
            courseOrQualification = course,
            institution = institution,
            expectedFinish = finishDate,
            courseHighlights = highlights
        )
        _educationList.update { currentList -> currentList + newEducation }
    }

    fun updateEducation(
        id: String,
        course: String,
        institution: String,
        finishDate: String,
        highlights: String
    ) {
        _educationList.update { currentList ->
            currentList.map {
                if (it.id == id) {
                    it.copy(
                        courseOrQualification = course,
                        institution = institution,
                        expectedFinish = finishDate,
                        courseHighlights = highlights
                    )
                } else {
                    it
                }
            }
        }
    }

    fun deleteEducation(id: String) {
        _educationList.update { currentList ->
            currentList.filterNot { it.id == id }
        }
    }
}