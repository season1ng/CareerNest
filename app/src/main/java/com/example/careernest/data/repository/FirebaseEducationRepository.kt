package com.example.careernest.data.repository

import com.example.careernest.data.model.Education
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseEducationRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun addEducation(userId: String, education: Education) {
        firestore.collection("users")
            .document(userId)
            .collection("educations")
            .document(education.id)
            .set(education)
            .await()
    }

    suspend fun getEducations(userId: String): List<Education> {
        val snapshot = firestore.collection("users")
            .document(userId)
            .collection("educations")
            .get()
            .await()
        return snapshot.toObjects(Education::class.java)
    }

    suspend fun deleteEducation(userId: String, educationId: String) {
        firestore.collection("users")
            .document(userId)
            .collection("educations")
            .document(educationId)
            .delete()
            .await()
    }
}
