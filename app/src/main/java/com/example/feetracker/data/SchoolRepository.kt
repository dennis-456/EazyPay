package com.example.feetracker.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class SchoolRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val studentsCollection = firestore.collection("students")
    private val paymentsCollection = firestore.collection("payments")
    private val schoolsCollection = firestore.collection("schools")

    private fun getCurrentSchoolId(): String = auth.currentUser?.uid ?: ""

    suspend fun getSchoolProfile(): School? {
        val schoolId = getCurrentSchoolId()
        if (schoolId.isEmpty()) return null
        return try {
            schoolsCollection.document(schoolId).get().await().toObject(School::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun getSchoolProfileFlow(): Flow<School?> = callbackFlow {
        val schoolId = getCurrentSchoolId()
        if (schoolId.isEmpty()) {
            trySend(null)
            return@callbackFlow
        }
        val listener = schoolsCollection.document(schoolId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(School::class.java))
            }
        awaitClose { listener.remove() }
    }

    suspend fun getAllSchools(): List<School> {
        return try {
            schoolsCollection.get().await().toObjects(School::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getStudents(): Flow<List<Student>> = callbackFlow {
        val schoolId = getCurrentSchoolId()
        if (schoolId.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }

        val listener = studentsCollection
            .whereEqualTo("schoolId", schoolId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val students = snapshot.toObjects<Student>()
                    trySend(students)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun addStudent(student: Student) {
        val docRef = studentsCollection.document()
        val newStudent = student.copy(id = docRef.id, schoolId = getCurrentSchoolId())
        docRef.set(newStudent).await()
    }

    suspend fun updateStudent(student: Student) {
        studentsCollection.document(student.id).set(student).await()
    }

    suspend fun deleteStudent(studentId: String) {
        studentsCollection.document(studentId).delete().await()
    }

    fun getPayments(studentId: String): Flow<List<Payment>> = callbackFlow {
        val listener = paymentsCollection
            .whereEqualTo("studentId", studentId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val payments = snapshot.toObjects<Payment>()
                    trySend(payments.sortedByDescending { it.paymentDate })
                }
            }
        awaitClose { listener.remove() }
    }

    fun getAllPayments(): Flow<List<Payment>> = callbackFlow {
        val schoolId = getCurrentSchoolId()
        val listener = paymentsCollection
            .whereEqualTo("schoolId", schoolId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val payments = snapshot.toObjects<Payment>()
                    trySend(payments.sortedByDescending { it.paymentDate })
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun recordPayment(payment: Payment) {
        val docRef = paymentsCollection.document()
        val newPayment = payment.copy(id = docRef.id, schoolId = getCurrentSchoolId())
        
        firestore.runTransaction { transaction ->
            val studentRef = studentsCollection.document(payment.studentId)
            val studentSnapshot = transaction.get(studentRef)
            val currentBalance = studentSnapshot.getDouble("balance") ?: 0.0
            
            transaction.set(docRef, newPayment)
            transaction.update(studentRef, "balance", currentBalance - payment.amountPaid)
        }.await()
    }
}
