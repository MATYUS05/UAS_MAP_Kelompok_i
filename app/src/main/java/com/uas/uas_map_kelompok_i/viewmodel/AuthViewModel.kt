package com.uas.uas_map_kelompok_i.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.uas.uas_map_kelompok_i.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Locale

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()
    private val _resetPasswordState = MutableStateFlow<AuthState>(AuthState.Idle)
    val resetPasswordState = _resetPasswordState.asStateFlow()
    private val _currentUserData = MutableStateFlow<User?>(null)
    val currentUserData = _currentUserData.asStateFlow()
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode = _isDarkMode.asStateFlow()

    init {
        if (auth.currentUser != null) {
            fetchUserData(auth.currentUser!!.uid)
        }
    }

    fun isUserLoggedIn(): Boolean = auth.currentUser != null

    fun toggleDarkMode(isDark: Boolean) {
        _isDarkMode.value = isDark
    }

    fun initCloudinary(context: Context) {
        val config = HashMap<String, String>()
        config["cloud_name"] = "dyzgu9suu"
        config["secure"] = "true"
        try { MediaManager.init(context, config) } catch (e: Exception) { }
    }

    fun register(email: String, pass: String, username: String) {
        _authState.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = task.result?.user?.uid ?: ""
                    val randomAvatarUrl = "https://ui-avatars.com/api/?name=$username&background=random&color=fff&size=256"

                    val newUser = User(
                        id = uid,
                        username = username,
                        email = email,
                        photoUrl = randomAvatarUrl,
                        joinDate = System.currentTimeMillis()
                    )

                    firestore.collection("users").document(uid).set(newUser)
                        .addOnSuccessListener {
                            _authState.value = AuthState.Success
                            fetchUserData(uid)
                        }
                        .addOnFailureListener { e ->
                            _authState.value = AuthState.Error("Gagal simpan data: ${e.message}")
                        }
                } else {
                    _authState.value = AuthState.Error(task.exception?.message ?: "Register gagal")
                }
            }
    }

    fun login(input: String, pass: String) {
        _authState.value = AuthState.Loading
        if (android.util.Patterns.EMAIL_ADDRESS.matcher(input).matches()) {
            loginWithEmail(input, pass)
        } else {
            firestore.collection("users").whereEqualTo("username", input).get()
                .addOnSuccessListener { documents ->
                    if (!documents.isEmpty) {
                        val email = documents.documents[0].getString("email") ?: ""
                        loginWithEmail(email, pass)
                    } else {
                        _authState.value = AuthState.Error("Username tidak ditemukan!")
                    }
                }
                .addOnFailureListener { _authState.value = AuthState.Error("Gagal cek username") }
        }
    }

    private fun loginWithEmail(email: String, pass: String) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _authState.value = AuthState.Success
                    fetchUserData(auth.currentUser!!.uid)
                } else {
                    _authState.value = AuthState.Error(task.exception?.message ?: "Login gagal")
                }
            }
    }

    fun resetPassword(email: String) {
        _resetPasswordState.value = AuthState.Loading
        auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
            if (task.isSuccessful) _resetPasswordState.value = AuthState.Success
            else _resetPasswordState.value = AuthState.Error(task.exception?.message ?: "Gagal")
        }
    }

    fun uploadProfilePicture(uri: Uri, uid: String) {
        MediaManager.get().upload(uri).unsigned("fitmate_preset")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val secureUrl = resultData["secure_url"] as String
                    updatePhotoUrlInFirestore(uid, secureUrl)
                }
                override fun onError(requestId: String, error: ErrorInfo) {
                    _authState.value = AuthState.Error("Upload gagal: ${error.description}")
                }
                override fun onReschedule(requestId: String, error: ErrorInfo) {}
            }).dispatch()
    }

    private fun updatePhotoUrlInFirestore(uid: String, url: String) {
        firestore.collection("users").document(uid).update("photoUrl", url)
            .addOnSuccessListener {
                fetchUserData(uid)
                _authState.value = AuthState.Success
            }
    }

    fun updateProfile(uid: String, newUsername: String, newBio: String) {
        val updates = mapOf("username" to newUsername, "bio" to newBio)
        firestore.collection("users").document(uid).update(updates)
            .addOnSuccessListener { fetchUserData(uid) }
    }

    fun deleteAccount(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val user = auth.currentUser
        val uid = user?.uid ?: return

        firestore.collection("users").document(uid).delete()
            .addOnSuccessListener {
                user.delete().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _authState.value = AuthState.Idle
                        _currentUserData.value = null
                        onSuccess()
                    } else {
                        onError(task.exception?.message ?: "Gagal hapus akun auth")
                    }
                }
            }
            .addOnFailureListener { onError("Gagal hapus data: ${it.message}") }
    }

    private fun fetchUserData(uid: String) {
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    _currentUserData.value = document.toObject(User::class.java)
                }
            }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState.Idle
        _currentUserData.value = null
    }

    fun resetState() { _authState.value = AuthState.Idle }
    fun resetPasswordStateToIdle() { _resetPasswordState.value = AuthState.Idle }

    fun getMemberSinceYear(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy", Locale.getDefault())
        return sdf.format(timestamp)
    }
}
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}