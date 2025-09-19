package com.example.careernest.data.repository

import com.example.careernest.data.model.Job
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import android.util.Log // Don't forget to import Log

class FirebaseJobRepository(
    private val firestore: FirebaseFirestore // <<--- ACCEPT FIRESTORE HERE
) : JobRepository {
    // Use the injected firestore instance
    private val jobsCollection = firestore.collection("jobs")

    override suspend fun getJobs(): List<Job> {
        return try {
            val snapshot = jobsCollection
                .orderBy("title")
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val job = doc.toObject(Job::class.java)
                job?.apply { id = doc.id } // attach Firestore document ID
            }
        } catch (e: Exception) {
            Log.e("FirebaseJobRepo", "Error getting jobs", e)
            emptyList()
        }
    }

    override suspend fun addJob(job: Job) {
        try {
            if (job.id.isEmpty()) {
                // Let Firestore generate the ID, then update the job object if needed
                val docRef = jobsCollection.document()
                job.id = docRef.id  // assign the generated doc ID to your Job object
                docRef.set(job).await()
            } else {
                jobsCollection.document(job.id).set(job).await()
            }
        } catch (e: Exception) {
            Log.e("FirebaseJobRepo", "Error adding job: $job", e)
            throw e // Or handle error in ViewModel
        }
    }

    override suspend fun searchJobs(
        query: String,
        types: Set<String>,
        remoteOptions: Set<String>,
        minSalary: Int?,
        maxSalary: Int?
    ): List<Job> {
        return try {
            var firestoreQuery: Query = jobsCollection

            if (types.isNotEmpty()) {
                firestoreQuery = firestoreQuery.whereIn("type", types.toList())
            }

            if (remoteOptions.isNotEmpty()) {
                firestoreQuery = firestoreQuery.whereIn("options", remoteOptions.toList())
            }

            if (minSalary != null) {
                firestoreQuery = firestoreQuery.whereGreaterThanOrEqualTo("minSalary", minSalary)
            }

            if (maxSalary != null) {
                firestoreQuery = firestoreQuery.whereLessThanOrEqualTo("maxSalary", maxSalary)
            }

            val jobs = firestoreQuery.get().await().toObjects(Job::class.java)

            if (query.isNotBlank()) {
                val words = query.split(" ").filter { it.isNotBlank() }
                jobs.filter { job ->
                    val text = "${job.title} ${job.companyName} ${job.location}"
                    words.all { word -> text.contains(word, ignoreCase = true) }
                }
            } else {
                jobs
            }
        } catch (e: Exception) {
            Log.e("FirebaseJobRepo", "Error searching jobs with query: $query", e)
            emptyList()
        }
    }

    override suspend fun getJobById(jobId: String): Job? {
        return try {
            val documentSnapshot = jobsCollection.document(jobId).get().await()
            if (documentSnapshot.exists()) {
                // toObject converts the document to your Job data class
                val job = documentSnapshot.toObject(Job::class.java)
                // Firestore document IDs are separate from the document data by default.
                // It's good practice to set the ID field in your Job object here.
                job?.id = documentSnapshot.id
                job
            } else {
                Log.d("FirebaseJobRepo", "Job with ID $jobId not found.")
                null
            }
        } catch (e: Exception) {
            Log.e("FirebaseJobRepo", "Error getting job by ID $jobId", e)
            null
        }
    }

    override suspend fun getJobsByCompany(companyId: String): List<Job> {
        return try {
            val snapshot = jobsCollection
                .whereEqualTo("companyId", companyId) // Filter by exact company name
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val job = doc.toObject(Job::class.java)
                job?.apply { id = doc.id }
            }
        } catch (e: Exception) {
            Log.e("FirebaseJobRepo", "Error getting jobs for company: $companyId", e)
            emptyList()
        }
    }

    override suspend fun incrementApplicationCount(jobId: String) {
        val jobRef = firestore.collection("jobs").document(jobId)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(jobRef)
            val currentCount = snapshot.getLong("applicationCount") ?: 0
            transaction.update(jobRef, "applicationCount", currentCount + 1)
        }.await()
    }
}