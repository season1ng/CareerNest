package com.example.careernest.data.repository

import com.example.careernest.data.model.JobPreferences
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

class FirebaseJobPreferencesRepository : JobPreferencesRepository {
    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun saveJobPreferences(userId: String, jobPreferences: JobPreferences) {
        firestore.collection("jobPreferences")
            .document(userId)
            .set(jobPreferences)
            .await()
    }

    override suspend fun loadJobPreferences(userId: String): JobPreferences? {
        val snapshot = firestore.collection("jobPreferences")
            .document(userId)
            .get()
            .await()
        return snapshot.toObject(JobPreferences::class.java)
    }
}
