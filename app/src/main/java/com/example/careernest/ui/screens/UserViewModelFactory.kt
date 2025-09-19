package com.example.careernest.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.careernest.auth.AuthManager
import com.example.careernest.data.repository.FirebaseUserRepository
import com.example.careernest.ui.viewmodels.employee.UserViewModel
import com.google.firebase.firestore.FirebaseFirestore

class UserViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            val firestoreInstance = FirebaseFirestore.getInstance()
            return UserViewModel(
                userRepository = FirebaseUserRepository(firestoreInstance),
                authManager = AuthManager()
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}