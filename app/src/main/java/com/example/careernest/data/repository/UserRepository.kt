package com.example.careernest.data.repository

import com.example.careernest.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface UserRepository {
    suspend fun getUser(userId: String): User
    suspend fun updateUser(user: User)
    suspend fun createUser(user: User)
    suspend fun deleteUser(userId: String)
    fun getUserFlow(userId: String): StateFlow<User>
    suspend fun incrementPendingApplications(userId: String)
}

class FakeUserRepository : UserRepository {
    private val _user = MutableStateFlow(
        User(
            id = "fake_user_id",
            firstName = "Jason",
            lastName = "Tan",
            email = "jasontan@gmail.com",
            phoneNumber = "",
            homeLocation = "",
            pendingApplications = 1,
            successfulApplications = 0,
            cancelledApplications = 0
        )
    )

    override suspend fun getUser(userId: String): User = _user.value

    override suspend fun updateUser(user: User) {
        _user.value = user
    }

    override suspend fun createUser(user: User) {
        _user.value = user
    }

    override suspend fun deleteUser(userId: String) {
        _user.value = User()
    }

    override suspend fun incrementPendingApplications(userId: String) {
        _user.value = User()
    }

    override fun getUserFlow(userId: String): StateFlow<User> = _user
}