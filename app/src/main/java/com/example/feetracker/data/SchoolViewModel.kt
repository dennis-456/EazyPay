package com.example.feetracker.data

import android.util.Base64
import android.util.Log
import com.example.feetracker.network.MpesaApiService
import com.example.feetracker.network.StkPushRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SchoolViewModel : ViewModel() {
    private val repository = SchoolRepository()
    private val userRepository = UserRepository()
    private val auth = FirebaseAuth.getInstance()

    // Safaricom Sandbox Credentials
    private val consumerKey = "ShIs6DKv4HFmX2357jSDFDL4sK8CigKrOSd7AOu6RcAEbgkr"
    private val consumerSecret = "cjVVK8EYlAaXvuNXNxgOezYb7wH2l9AEEfu4HQxbNRUoXytcI9CypZYAxxUdWVcR"
    private val passkey = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919"
    private val shortCode = "174379"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://sandbox.safaricom.co.ke/") 
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val mpesaService = retrofit.create(MpesaApiService::class.java)

    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students.asStateFlow()

    private val _selectedStudentPayments = MutableStateFlow<List<Payment>>(emptyList())
    val selectedStudentPayments: StateFlow<List<Payment>> = _selectedStudentPayments.asStateFlow()

    private val _allPayments = MutableStateFlow<List<Payment>>(emptyList())
    val allPayments: StateFlow<List<Payment>> = _allPayments.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentSchool = MutableStateFlow<School?>(null)
    val currentSchool: StateFlow<School?> = _currentSchool.asStateFlow()

    private val _schools = MutableStateFlow<List<School>>(emptyList())
    val schools: StateFlow<List<School>> = _schools.asStateFlow()

    init {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            checkSubscriptionAndLoad(currentUser.uid)
        }
    }

    private fun checkSubscriptionAndLoad(uid: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val role = userRepository.getUserRole(uid)
            val school = repository.getSchoolProfile()
            if (school != null) {
                _currentSchool.value = school
                val now = System.currentTimeMillis()
                if (school.subscriptionEndDate > now || role == UserRole.SUPER_ADMIN) {
                    _authState.value = AuthState.Authenticated(uid, role)
                    loadData()
                } else {
                    _authState.value = AuthState.SubscriptionExpired
                }
            } else {
                // First time setup or profile missing
                _authState.value = AuthState.Authenticated(uid, role)
                loadData()
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getSchoolProfileFlow()
                .catch { e -> Log.e("ViewModel", "School profile load error", e) }
                .collect { _currentSchool.value = it }
        }
        viewModelScope.launch {
            repository.getStudents()
                .catch { e ->
                    _authState.value = AuthState.Error("Data access error: ${e.message}")
                }
                .collect {
                    if (it.isEmpty() && auth.currentUser != null) {
                        // Optional: Seed initial sample data for new users to see entries
                        seedSampleData()
                    }
                    _students.value = it
                }
        }
        viewModelScope.launch {
            repository.getAllPayments()
                .catch { e -> Log.e("ViewModel", "Payments load error", e) }
                .collect {
                    _allPayments.value = it
                }
        }
    }

    private fun seedSampleData() {
        viewModelScope.launch {
            val samples = listOf(
                Student(name = "Dennis Kim", admissionNumber = "ADM001", course = "Software Engineering", totalFees = 50000.0, balance = 15000.0),
                Student(name = "Jane Smith", admissionNumber = "ADM002", course = "Business Admin", totalFees = 45000.0, balance = 0.0),
                Student(name = "John Doe", admissionNumber = "ADM003", course = "Marketing", totalFees = 40000.0, balance = 10000.0)
            )
            samples.forEach { repository.addStudent(it) }
        }
    }

    fun signIn(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = auth.signInWithEmailAndPassword(email, pass).await()
                if (result.user != null) {
                    val uid = result.user!!.uid
                    val role = userRepository.getUserRole(uid)
                    _authState.value = AuthState.Authenticated(uid, role)
                    loadData()
                } else {
                    _authState.value = AuthState.Error("Login failed")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Authentication failed")
            }
        }
    }

    fun signUp(email: String, pass: String, businessType: BusinessType = BusinessType.SCHOOL) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = auth.createUserWithEmailAndPassword(email, pass).await()
                if (result.user != null) {
                    val uid = result.user!!.uid
                    // Create initial school/business profile
                    val newSchool = School(
                        id = uid,
                        email = email,
                        name = email.split("@")[0].replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                        businessType = businessType,
                        subscriptionEndDate = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000) // 7 days trial
                    )
                    repository.updateSchoolProfile(newSchool)
                    _currentSchool.value = newSchool
                    
                    val role = if (email == "admin@feetracker.com") UserRole.SUPER_ADMIN else UserRole.SCHOOL_ADMIN
                    try {
                        userRepository.saveUserRole(uid, role)
                    } catch (e: Exception) {
                        Log.e("SchoolViewModel", "Database write failed: ${e.message}")
                        // We still authenticated, but the role didn't save. 
                        // In a real app, you might want to retry or show a specific error.
                    }
                    
                    _authState.value = AuthState.Authenticated(uid, role)
                    loadData()
                } else {
                    _authState.value = AuthState.Error("Registration failed")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _authState.value = AuthState.Initial
        _students.value = emptyList()
        _currentSchool.value = null
        _schools.value = emptyList()
    }

    fun setupOwnerAccount() {
        viewModelScope.launch {
            userRepository.initializeOwner("admin@feetracker.com", "AdminPassword123!")
        }
    }

    suspend fun getUserRole(uid: String): UserRole {
        return userRepository.getUserRole(uid)
    }

    fun fetchAllSchools() {
        viewModelScope.launch {
            _schools.value = repository.getAllSchools()
        }
    }

    fun renewSubscription() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // In a real app, this would be called after a successful M-Pesa payment for the subscription
                val current = _currentSchool.value ?: School(id = auth.currentUser?.uid ?: "")
                val newEndDate = maxOf(System.currentTimeMillis(), current.subscriptionEndDate) + (30L * 24 * 60 * 60 * 1000)
                val updatedSchool = current.copy(subscriptionEndDate = newEndDate, isSubscriptionActive = true)
                repository.updateSchoolProfile(updatedSchool)
                _currentSchool.value = updatedSchool
                _authState.value = AuthState.Authenticated(auth.currentUser?.uid ?: "")
                loadData()
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Subscription renewal failed: ${e.message}")
            }
        }
    }

    fun addStudent(name: String, admissionNumber: String, course: String, phone: String, totalFees: Double) {
        viewModelScope.launch {
            val student = Student(
                name = name,
                admissionNumber = admissionNumber,
                course = course,
                phone = phone,
                totalFees = totalFees,
                balance = totalFees
            )
            repository.addStudent(student)
        }
    }

    fun updateStudent(student: Student) {
        viewModelScope.launch {
            repository.updateStudent(student)
        }
    }

    fun deleteStudent(studentId: String) {
        viewModelScope.launch {
            repository.deleteStudent(studentId)
        }
    }

    fun selectStudent(studentId: String) {
        viewModelScope.launch {
            repository.getPayments(studentId)
                .catch { e ->
                    _authState.value = AuthState.Error("Failed to load payments: ${e.message}")
                }
                .collect {
                    _selectedStudentPayments.value = it
                }
        }
    }

    fun recordPayment(studentId: String, amount: Double, date: String, receiptNumber: String) {
        val currentUser = auth.currentUser
        val schoolId = currentUser?.uid ?: ""
        
        viewModelScope.launch {
            val student = _students.value.find { it.id == studentId }
            val payment = Payment(
                schoolId = schoolId,
                studentId = studentId,
                studentName = student?.name ?: "Unknown",
                amountPaid = amount,
                paymentDate = date,
                receiptNumber = receiptNumber
            )
            repository.recordPayment(payment)
            
            // Trigger automatic SMS
            sendSmsNotification(studentId, amount)
        }
    }

    private fun sendSmsNotification(studentId: String, amount: Double) {
        viewModelScope.launch {
            val student = _students.value.find { it.id == studentId }
            if (student != null) {
                val message = "Dear Parent, we have received KSh $amount for ${student.name}. New Balance: KSh ${student.balance - amount}. Thank you for using EazyPay."
                // Integrate with SMS Gateway (e.g., Africa's Talking)
                println("SENDING SMS to ${student.phone}: $message")
            }
        }
    }

    fun initiateMpesaPayment(studentId: String, phone: String, amount: Double) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            try {
                // 1. Generate Auth Token
                val authString = "$consumerKey:$consumerSecret"
                val encodedAuth = Base64.encodeToString(authString.toByteArray(), Base64.NO_WRAP)
                val authResponse = mpesaService.getAccessToken("Basic $encodedAuth")
                
                if (!authResponse.isSuccessful || authResponse.body() == null) {
                    _authState.value = AuthState.Error("Auth Failed: ${authResponse.code()}")
                    return@launch
                }
                
                val token = authResponse.body()!!.accessToken
                
                // 2. Prepare STK Push Request
                val timestamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
                val passwordString = "$shortCode$passkey$timestamp"
                val password = Base64.encodeToString(passwordString.toByteArray(), Base64.NO_WRAP)
                
                val formattedPhone = if (phone.startsWith("0")) {
                    "254" + phone.substring(1)
                } else if (phone.startsWith("+")) {
                    phone.substring(1)
                } else {
                    phone
                }

                val stkRequest = StkPushRequest(
                    businessShortCode = shortCode,
                    password = password,
                    timestamp = timestamp,
                    amount = amount.toInt(),
                    partyA = formattedPhone,
                    partyB = shortCode,
                    phoneNumber = formattedPhone,
                    callBackURL = "https://mydomain.com/path", // Sandbox requirement, though we won't receive it locally
                    accountReference = studentId.take(12),
                    transactionDesc = "Fee Payment"
                )

                // 3. Send STK Push
                val response = mpesaService.initiateStkPush("Bearer $token", stkRequest)

                if (response.isSuccessful && response.body()?.responseCode == "0") {
                    Log.d("Mpesa", "STK Push initiated successfully")
                    _authState.value = AuthState.Authenticated(auth.currentUser?.uid ?: "")
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("Mpesa", "STK Error: $errorBody")
                    _authState.value = AuthState.Error(response.body()?.customerMessage ?: "STK Push Failed")
                }
            } catch (e: Exception) {
                Log.e("Mpesa", "Exception", e)
                _authState.value = AuthState.Error("Connection Error: ${e.localizedMessage}")
            }
        }
    }
}

sealed class AuthState {
    object Initial : AuthState()
    object Loading : AuthState()
    object SubscriptionExpired : AuthState()
    data class Authenticated(val userId: String, val role: UserRole = UserRole.SCHOOL_ADMIN) : AuthState()
    data class Error(val message: String) : AuthState()
}
