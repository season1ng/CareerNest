package com.example.careernest.ui.viewmodels.employee

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.careernest.data.model.User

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
}