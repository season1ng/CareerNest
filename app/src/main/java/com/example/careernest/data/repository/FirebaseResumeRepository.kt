package com.example.careernest.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import com.example.careernest.data.model.*

class FirebaseResumeRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ResumeRepository {

    private val _resume = MutableStateFlow<Resume?>(null)
    private val resumesCollection = firestore.collection("resumes")

    override suspend fun getResume(): Resume? = _resume.value

    override suspend fun saveResume(resume: Resume) {
        try {
            // Validate required fields
            if (resume.userId.isBlank()) {
                throw Exception("User ID is empty. Cannot save to Firebase.")
            }

            // Use userId as document ID for easier retrieval
            val documentId = resume.userId
            
            // Create a map for Firestore
            val resumeData = mapOf(
                "id" to documentId,
                "userId" to resume.userId,
                "personalInfo" to mapOf(
                    "fullName" to resume.personalInfo.fullName,
                    "title" to resume.personalInfo.title,
                    "phone" to resume.personalInfo.phone,
                    "email" to resume.personalInfo.email,
                    "address" to resume.personalInfo.address,
                    "profile" to resume.personalInfo.profile
                ),
                "education" to resume.education.map { edu ->
                    mapOf(
                        "id" to edu.id,
                        "degree" to edu.degree,
                        "institution" to edu.institution,
                        "location" to edu.location,
                        "department" to edu.department,
                        "startYear" to edu.startYear,
                        "endYear" to edu.endYear
                    )
                },
                "workExperience" to resume.workExperience.map { exp ->
                    mapOf(
                        "position" to exp.position,
                        "company" to exp.company,
                        "location" to exp.location,
                        "startDate" to exp.startDate,
                        "endDate" to exp.endDate,
                        "responsibilities" to exp.responsibilities
                    )
                },
                "coreSkills" to resume.coreSkills,
                "additionalExpertise" to resume.additionalExpertise.map { exp ->
                    mapOf(
                        "skill" to exp.skill,
                        "experience" to exp.experience
                    )
                },
                "lastModified" to resume.lastModified
            )

            resumesCollection.document(documentId).set(resumeData).await()
            _resume.value = resume.copy(id = documentId)

        } catch (e: Exception) {
            e.printStackTrace()
            throw Exception("Failed to save resume: ${e.message}")
        }
    }

    override suspend fun deleteResume() {
        try {
            val currentResume = _resume.value
            if (currentResume != null) {
                resumesCollection.document(currentResume.userId).delete().await()
                _resume.value = null
            }
        } catch (e: Exception) {
            throw Exception("Failed to delete resume: ${e.message}")
        }
    }

    override fun getResumeFlow(): StateFlow<Resume?> = _resume

    // Load resume for specific user
    suspend fun loadUserResume(userId: String) {
        try {
            val documentSnapshot = resumesCollection.document(userId).get().await()
            
            if (documentSnapshot.exists()) {
                val data = documentSnapshot.data ?: return
                
                // Parse personal info
                val personalInfoData = data["personalInfo"] as? Map<*, *>
                val personalInfo = PersonalInfo(
                    fullName = personalInfoData?.get("fullName") as? String ?: "",
                    title = personalInfoData?.get("title") as? String ?: "",
                    phone = personalInfoData?.get("phone") as? String ?: "",
                    email = personalInfoData?.get("email") as? String ?: "",
                    address = personalInfoData?.get("address") as? String ?: "",
                    profile = personalInfoData?.get("profile") as? String ?: ""
                )
                
                // Parse education
                val educationData = data["education"] as? List<*> ?: emptyList<Any>()
                val education = educationData.mapNotNull { eduData ->
                    val eduMap = eduData as? Map<*, *>
                    if (eduMap != null) {
                        Education(
                            id = eduMap["id"] as? String ?: "",
                            degree = eduMap["degree"] as? String ?: "",
                            institution = eduMap["institution"] as? String ?: "",
                            location = eduMap["location"] as? String ?: "",
                            department = eduMap["department"] as? String ?: "",
                            startYear = eduMap["startYear"] as? String ?: "",
                            endYear = eduMap["endYear"] as? String ?: ""
                        )
                    } else null
                }
                
                // Parse work experience
                val workExperienceData = data["workExperience"] as? List<*> ?: emptyList<Any>()
                val workExperience = workExperienceData.mapNotNull { expData ->
                    val expMap = expData as? Map<*, *>
                    if (expMap != null) {
                        WorkExperience(
                            position = expMap["position"] as? String ?: "",
                            company = expMap["company"] as? String ?: "",
                            location = expMap["location"] as? String ?: "",
                            startDate = expMap["startDate"] as? String ?: "",
                            endDate = expMap["endDate"] as? String ?: "",
                            responsibilities = (expMap["responsibilities"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                        )
                    } else null
                }
                
                // Parse core skills
                val coreSkills = (data["coreSkills"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                
                // Parse additional expertise
                val additionalExpertiseData = data["additionalExpertise"] as? List<*> ?: emptyList<Any>()
                val additionalExpertise = additionalExpertiseData.mapNotNull { expData ->
                    val expMap = expData as? Map<*, *>
                    if (expMap != null) {
                        AdditionalExpertise(
                            skill = expMap["skill"] as? String ?: "",
                            experience = expMap["experience"] as? String ?: ""
                        )
                    } else null
                }
                
                val resume = Resume(
                    id = data["id"] as? String ?: userId,
                    userId = data["userId"] as? String ?: userId,
                    personalInfo = personalInfo,
                    education = education,
                    workExperience = workExperience,
                    coreSkills = coreSkills,
                    additionalExpertise = additionalExpertise,
                    lastModified = data["lastModified"] as? Long ?: System.currentTimeMillis()
                )
                
                _resume.value = resume
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw Exception("Failed to load resume: ${e.message}")
        }
    }
}