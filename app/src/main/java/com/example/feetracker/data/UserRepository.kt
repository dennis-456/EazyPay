package com.example.feetracker.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import kotlinx.coroutines.tasks.await

class UserRepository {
    // Using explicit URL to ensure connectivity if google-services.json is outdated
    private val dbUrl = "https://paymenttracker-c9237-default-rtdb.firebaseio.com/"
    private val database = FirebaseDatabase.getInstance(dbUrl).getReference("users")
    private val auth = FirebaseAuth.getInstance()

    suspend fun saveUserRole(userId: String, role: UserRole) {
        try {
            Log.d("UserRepository", "Saving role ${role.name} for user $userId")
            database.child(userId).child("role").setValue(role.name).await()
            Log.d("UserRepository", "Role saved successfully")
        } catch (e: Exception) {
            Log.e("UserRepository", "Error saving user role: ${e.message}", e)
            throw e // Re-throw to handle in ViewModel
        }
    }

    suspend fun getUserRole(userId: String): UserRole {
        return try {
            val task = database.child(userId).child("role").get()
            val snapshot: DataSnapshot = task.await()
            val roleName = snapshot.getValue(String::class.java)
            Log.d("UserRepository", "Retrieved role: $roleName for user $userId")
            if (roleName != null) UserRole.valueOf(roleName) else UserRole.SCHOOL_ADMIN
        } catch (e: Exception) {
            Log.e("UserRepository", "Error getting user role: ${e.message}")
            UserRole.SCHOOL_ADMIN
        }
    }

    suspend fun initializeOwner(email: String, pass: String) {
        try {
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val userId = result.user?.uid
            if (userId != null) {
                saveUserRole(userId, UserRole.SUPER_ADMIN)
            }
        } catch (e: Exception) {
            val userId = auth.currentUser?.uid
            if (userId != null && auth.currentUser?.email == email) {
                saveUserRole(userId, UserRole.SUPER_ADMIN)
            }
        }
    }
}
