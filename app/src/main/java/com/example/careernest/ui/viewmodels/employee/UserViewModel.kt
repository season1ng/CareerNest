package com.example.careernest.ui.viewmodels.employee

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.auth.AuthManager
import com.example.careernest.data.model.User
import com.example.careernest.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID
import android.util.Base64
import java.io.ByteArrayOutputStream
import android.graphics.BitmapFactory

class UserViewModel(
    private val userRepository: UserRepository,
    private val authManager: AuthManager
) : ViewModel() {

    private val _user = MutableStateFlow(User())
    private val currentUserId: String = authManager.getCurrentUserId() ?: authManager.getMockUserId()

    val user: StateFlow<User> = userRepository.getUserFlow(currentUserId)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _formState = MutableStateFlow(FormState())

    init {
        viewModelScope.launch {
            _isLoading.value = true // Indicate initial loading
            userRepository.getUserFlow(currentUserId)
                .onStart { _isLoading.value = true } // Also can be set here
                .catch { e ->
                    _errorMessage.value = "Failed to load user data: ${e.message}"
                    _isLoading.value = false
                }
                .collect { R_user -> // Renamed to avoid confusion with the val user
                    _user.value = R_user // Update internal _user if needed
                    _isLoading.value = false // Data received
                    // If initializing formState based on user data:
                    // initializeForm(R_user.firstName, R_user.lastName, ...)
                }
        }
    }

    fun initializeForm(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        homeLocation: String
    ) {
        _formState.value = FormState(
            firstName = firstName,
            lastName = lastName,
            email = email,
            phoneNumber = phoneNumber,
            homeLocation = homeLocation
        )
    }

    fun updateFormField(fieldName: String, value: String) {
        _formState.value = when (fieldName) {
            "firstName" -> _formState.value.copy(firstName = value)
            "lastName" -> _formState.value.copy(lastName = value)
            "email" -> _formState.value.copy(email = value)
            "phoneNumber" -> _formState.value.copy(phoneNumber = value)
            "homeLocation" -> _formState.value.copy(homeLocation = value)
            else -> _formState.value
        }
    }

    fun updateUser(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        homeLocation: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val currentUserData = user.value
                val updatedUser = currentUserData.copy(
                    id = currentUserId,
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    homeLocation = homeLocation
                )

                userRepository.updateUser(updatedUser)

                _formState.value = FormState(
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    homeLocation = homeLocation
                )
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update user: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createUserProfile(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        homeLocation: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val newUser = User(
                    id = currentUserId,
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    homeLocation = homeLocation,
                    profilePictureUrl = "",
                    pendingApplications = 0,
                    successfulApplications = 0,
                    cancelledApplications = 0
                )

                userRepository.createUser(newUser)

                _formState.value = FormState(
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    homeLocation = homeLocation
                )
            } catch (e: Exception) {
                _errorMessage.value = "Failed to create user profile: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun updateProfilePicture(context: Context, imageUri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // Convert image URI to Base64 string for storage
                val base64Image = convertImageToBase64(context, imageUri)
                
                val currentUserData = user.value
                val updatedUser = currentUserData.copy(
                    profilePictureUrl = base64Image
                )

                userRepository.updateUser(updatedUser)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update profile picture: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteProfilePicture() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val currentUserData = user.value
                val updatedUser = currentUserData.copy(
                    profilePictureUrl = ""
                )

                userRepository.updateUser(updatedUser)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to delete profile picture: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun convertImageToBase64(context: Context, imageUri: Uri): String {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            
            if (bytes != null) {
                // Compress the image to reduce storage size
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                val compressedBitmap = compressBitmap(bitmap, 512, 512) // Resize to max 512x512
                
                val outputStream = ByteArrayOutputStream()
                compressedBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, outputStream)
                val compressedBytes = outputStream.toByteArray()
                outputStream.close()
                
                Base64.encodeToString(compressedBytes, Base64.DEFAULT)
            } else {
                throw Exception("Failed to read image")
            }
        } catch (e: Exception) {
            throw Exception("Error converting image: ${e.message}")
        }
    }
    
    private fun compressBitmap(bitmap: android.graphics.Bitmap, maxWidth: Int, maxHeight: Int): android.graphics.Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }
        
        val aspectRatio = width.toFloat() / height.toFloat()
        val (newWidth, newHeight) = if (aspectRatio > 1) {
            maxWidth to (maxWidth / aspectRatio).toInt()
        } else {
            (maxHeight * aspectRatio).toInt() to maxHeight
        }
        
        return android.graphics.Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}

data class FormState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val homeLocation: String = ""
)