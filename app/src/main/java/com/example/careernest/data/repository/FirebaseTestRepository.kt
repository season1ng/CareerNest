package com.example.careernest.data.repository

import android.util.Log
import com.google.firebase.database.FirebaseDatabase

class FirebaseTestRepository {

    fun testFirebaseConnection() {
        val database = FirebaseDatabase.getInstance()
        val testRef = database.getReference("test")

        testRef.setValue("Hello Firebase!")
            .addOnSuccessListener {
                Log.d("FirebaseTest", "Firebase connection successful!")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseTest", "Firebase connection failed: ${e.message}")
            }
    }
}