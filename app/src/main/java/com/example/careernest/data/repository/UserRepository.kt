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
    suspend fun getUsersByIds(userIds: List<String>): List<User>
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

    override suspend fun getUsersByIds(userIds: List<String>): List<User> {
        // For the fake, we can just check if the requested ID list contains our one fake user's ID.
        return if (userIds.contains(_user.value.id)) {
            listOf(_user.value)
        } else {
            emptyList()
        }
    }

    override fun getUserFlow(userId: String): StateFlow<User> = _user
}