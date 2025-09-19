package com.example.careernest.data.repository

import android.util.Log
import com.example.careernest.data.model.User
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

class FirebaseUserRepository(
    private val firestore: FirebaseFirestore
) : UserRepository {

    private val usersRef = firestore.collection("users")
    private val listeners = mutableMapOf<String, ListenerRegistration>()

    private val userFlows = mutableMapOf<String, MutableStateFlow<User>>()

    override suspend fun getUser(userId: String): User {
        return try {
            Log.d("FirebaseUserRepo", "Getting user: $userId")
            val snapshot = usersRef.document(userId).get().await()
            val user = snapshot.toObject(User::class.java) ?: User(id = userId)
            Log.d("FirebaseUserRepo", "User retrieved: $user")
            user
        } catch (e: Exception) {
            Log.e("FirebaseUserRepo", "Error getting user: ${e.message}", e)
            User(id = userId)
        }
    }

    override suspend fun updateUser(user: User) {
        try {
            Log.d("FirebaseUserRepo", "Updating user: $user")
            usersRef.document(user.id).set(user).await()
            getUserFlowForUser(user.id).value = user
            Log.d("FirebaseUserRepo", "User updated successfully")
        } catch (e: Exception) {
            Log.e("FirebaseUserRepo", "Error updating user: ${e.message}", e)
            throw e
        }
    }

    override fun getUserFlow(userId: String): StateFlow<User> {
        return getUserFlowForUser(userId)
    }

    private fun getUserFlowForUser(userId: String): MutableStateFlow<User> {
        return userFlows.getOrPut(userId) {
            val flow = MutableStateFlow(User(id = userId))
            // Remove previous listener if exists
            listeners[userId]?.remove()
            // Listen to Firestore real-time updates
            val registration = usersRef.document(userId).addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirebaseUserRepo", "Firestore error: ${error.message}")
                    return@addSnapshotListener
                }
                val user = snapshot?.toObject(User::class.java) ?: User(id = userId)
                Log.d("FirebaseUserRepo", "Real-time update for user: $user")
                flow.value = user
            }
            listeners[userId] = registration
            flow
        }
    }

    override suspend fun createUser(user: User) {
        try {
            Log.d("FirebaseUserRepo", "Creating user: $user")
            usersRef.document(user.id).set(user).await()
            getUserFlowForUser(user.id).value = user
            Log.d("FirebaseUserRepo", "User created successfully")
        } catch (e: Exception) {
            Log.e("FirebaseUserRepo", "Error creating user: ${e.message}", e)
            throw e
        }
    }

    override suspend fun deleteUser(userId: String) {
        try {
            Log.d("FirebaseUserRepo", "Deleting user: $userId")
            usersRef.document(userId).delete().await()
            getUserFlowForUser(userId).value = User()
            Log.d("FirebaseUserRepo", "User deleted successfully")
        } catch (e: Exception) {
            Log.e("FirebaseUserRepo", "Error deleting user: ${e.message}", e)
            throw e
        }
    }

    override suspend fun incrementPendingApplications(userId: String) {
        val userRef = usersRef.document(userId)
        try {
            // Using FieldValue.increment for atomic and safe increment
            userRef.update("pendingApplications", FieldValue.increment(1)).await()
            Log.d("FirebaseUserRepository", "Successfully incremented pending applications for user $userId")
        } catch (e: Exception) {
            Log.e("FirebaseUserRepository", "Error incrementing pending applications for user $userId", e)
            // Re-throw the exception to be handled by the caller (ViewModel)
            // This allows the ViewModel to update the UI with an error state
            throw e
        }
    }

    override suspend fun getUsersByIds(userIds: List<String>): List<User> {
        // Firestore 'in' queries are limited to 30 items per query.
        // If the provided list is empty, return an empty list immediately to avoid a Firebase error.
        if (userIds.isEmpty()) {
            return emptyList()
        }

        return try {
            Log.d("FirebaseUserRepo", "Getting users by IDs: $userIds")
            // Use the 'whereIn' operator to fetch all documents where the 'id' field
            // is present in the provided list of userIds.
            val snapshot = usersRef.whereIn("id", userIds).get().await()
            val users = snapshot.toObjects(User::class.java)
            Log.d("FirebaseUserRepo", "Retrieved ${users.size} users")
            users
        } catch (e: Exception) {
            Log.e("FirebaseUserRepo", "Error getting users by IDs: ${e.message}", e)
            emptyList() // Return an empty list on failure
        }
    }
}