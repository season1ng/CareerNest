package com.example.careernest.ui.viewmodels.employee

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.careernest.data.model.User
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.asStateFlow

class ProfileViewModel : ViewModel() {
    private val _user = MutableStateFlow(
        User(
            id = "1",
            firstName = "Jason",
            lastName = "Tan",
            email = "jasontan@gmail.com",
            pendingApplications = 1,
            successfulApplications = 0,
            cancelledApplications = 0
        )
    )
    val user: StateFlow<User> = _user
    private val _signedOut = MutableStateFlow(false)

    // This is the public, read-only version the UI will observe.
    val signedOut = _signedOut.asStateFlow()
    fun onSignOutClicked() {
        // This one line clears the user's session from the device.
        Firebase.auth.signOut()

        // Now, signal to the UI that the sign-out is complete.
        _signedOut.value = true
    }
    fun onNavigationHandled() {
        _signedOut.value = false
    }
}