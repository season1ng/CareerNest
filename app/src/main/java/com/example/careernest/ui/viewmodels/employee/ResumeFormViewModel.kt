package com.example.careernest.ui.viewmodels.employee

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.careernest.data.model.*

class ResumeFormViewModel : ViewModel() {
    
    // Form state that survives configuration changes through ViewModel
    var personalInfo by mutableStateOf(PersonalInfo())
        private set
    
    var educationList by mutableStateOf(listOf(Education()))
        private set
    
    var workExperienceList by mutableStateOf(listOf(WorkExperience()))
        private set
    
    var coreSkills by mutableStateOf(emptyList<String>())
        private set
    
    var additionalExpertise by mutableStateOf(emptyList<AdditionalExpertise>())
        private set
    
    var newSkill by mutableStateOf("")
        private set
    
    // Update methods
    fun updatePersonalInfo(personalInfo: PersonalInfo) {
        this.personalInfo = personalInfo
    }
    
    fun updateEducationList(educationList: List<Education>) {
        this.educationList = educationList
    }
    
    fun updateWorkExperienceList(workExperienceList: List<WorkExperience>) {
        this.workExperienceList = workExperienceList
    }
    
    fun updateCoreSkills(coreSkills: List<String>) {
        this.coreSkills = coreSkills
    }
    
    fun updateAdditionalExpertise(additionalExpertise: List<AdditionalExpertise>) {
        this.additionalExpertise = additionalExpertise
    }
    
    fun updateNewSkill(newSkill: String) {
        this.newSkill = newSkill
    }
    
    // Helper methods for updating individual items
    fun updateEducationItem(index: Int, education: Education) {
        this.educationList = educationList.mapIndexed { i, edu ->
            if (i == index) education else edu
        }
    }
    
    fun updateWorkExperienceItem(index: Int, workExperience: WorkExperience) {
        this.workExperienceList = workExperienceList.mapIndexed { i, exp ->
            if (i == index) workExperience else exp
        }
    }
    
    fun removeEducationItem(index: Int) {
        if (educationList.size > 1) {
            this.educationList = educationList.filterIndexed { i, _ -> i != index }
        }
    }
    
    fun removeWorkExperienceItem(index: Int) {
        if (workExperienceList.size > 1) {
            this.workExperienceList = workExperienceList.filterIndexed { i, _ -> i != index }
        }
    }
    
    fun removeCoreSkill(index: Int) {
        this.coreSkills = coreSkills.filterIndexed { i, _ -> i != index }
    }
    
    fun addEducationItem() {
        this.educationList = educationList + Education()
    }
    
    fun addWorkExperienceItem() {
        this.workExperienceList = workExperienceList + WorkExperience()
    }
    
    fun addCoreSkill(skill: String) {
        if (skill.isNotBlank()) {
            this.coreSkills = coreSkills + skill
        }
    }
    
    fun addAdditionalExpertiseItem() {
        this.additionalExpertise = additionalExpertise + AdditionalExpertise()
    }
    
    fun updateAdditionalExpertiseItem(index: Int, expertise: AdditionalExpertise) {
        this.additionalExpertise = additionalExpertise.mapIndexed { i, exp ->
            if (i == index) expertise else exp
        }
    }
    
    // Methods for managing responsibilities within work experience
    fun updateWorkExperienceResponsibility(workIndex: Int, respIndex: Int, responsibility: String) {
        this.workExperienceList = workExperienceList.mapIndexed { i, exp ->
            if (i == workIndex) {
                val newResponsibilities = exp.responsibilities.mapIndexed { rIndex, resp ->
                    if (rIndex == respIndex) responsibility else resp
                }
                exp.copy(responsibilities = newResponsibilities)
            } else exp
        }
    }
    
    fun removeWorkExperienceResponsibility(workIndex: Int, respIndex: Int) {
        this.workExperienceList = workExperienceList.mapIndexed { i, exp ->
            if (i == workIndex) {
                val newResponsibilities = exp.responsibilities.filterIndexed { rIndex, _ -> rIndex != respIndex }
                exp.copy(responsibilities = newResponsibilities)
            } else exp
        }
    }
    
    fun addWorkExperienceResponsibility(workIndex: Int) {
        this.workExperienceList = workExperienceList.mapIndexed { i, exp ->
            if (i == workIndex) {
                exp.copy(responsibilities = exp.responsibilities + "")
            } else exp
        }
    }
    
    // Initialize from existing resume
    fun initializeFromResume(resume: Resume?) {
        resume?.let {
            personalInfo = it.personalInfo
            educationList = it.education.ifEmpty { listOf(Education()) }
            workExperienceList = it.workExperience.ifEmpty { listOf(WorkExperience()) }
            coreSkills = it.coreSkills
            additionalExpertise = it.additionalExpertise
        }
    }
    
    // Get current form state as Resume object
    fun getCurrentResumeState(existingResume: Resume?): Resume {
        return (existingResume ?: Resume()).copy(
            personalInfo = personalInfo,
            education = educationList.filter { it.degree.isNotBlank() || it.institution.isNotBlank() },
            workExperience = workExperienceList.filter { it.position.isNotBlank() || it.company.isNotBlank() },
            coreSkills = coreSkills,
            additionalExpertise = additionalExpertise.filter { it.skill.isNotBlank() },
            lastModified = System.currentTimeMillis()
        )
    }
}