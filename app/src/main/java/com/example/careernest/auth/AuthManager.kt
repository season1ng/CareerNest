package com.example.careernest.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


import android.content.Context
import android.content.SharedPreferences

class AuthManager(private val context: Context? = null) {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser

    private val _isSignedIn = MutableStateFlow(false)
    val isSignedIn: StateFlow<Boolean> = _isSignedIn

    init {
        // Listen to auth state changes
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            _currentUser.value = user
            _isSignedIn.value = user != null
        }
    }

    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    fun getCurrentUserEmail(): String? {
        return auth.currentUser?.email
    }

    // For demo purposes - create a persistent mock user ID
    fun getPersistentUserId(): String {
        if (context == null) {
            // fallback to random if context not provided
            return "demo_user_${System.currentTimeMillis()}"
        }
        val prefs: SharedPreferences = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        var userId = prefs.getString("persistent_user_id", null)
        if (userId == null) {
            userId = "demo_user_${System.currentTimeMillis()}"
            prefs.edit().putString("persistent_user_id", userId).apply()
        }
        return userId
    }
}