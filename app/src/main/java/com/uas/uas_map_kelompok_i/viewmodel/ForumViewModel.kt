package com.uas.uas_map_kelompok_i.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.uas.uas_map_kelompok_i.model.Comment
import com.uas.uas_map_kelompok_i.model.ForumPost
import com.uas.uas_map_kelompok_i.model.User
import com.uas.uas_map_kelompok_i.network.PredictionRequest
import com.uas.uas_map_kelompok_i.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class ForumViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val _posts = MutableStateFlow<List<ForumPost>>(emptyList())
    val posts = _posts.asStateFlow()
    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments = _comments.asStateFlow()
    private val _isValidating = MutableStateFlow(false)
    val isValidating = _isValidating.asStateFlow()
    private val _isToxicDetected = MutableStateFlow(false)
    val isToxicDetected = _isToxicDetected.asStateFlow()
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()
    private val _validationState = MutableStateFlow<String?>(null)
    val validationState = _validationState.asStateFlow()

    init {
        fetchPosts()
    }

    fun resetValidationState() {
        _isValidating.value = false
        _isToxicDetected.value = false
        _errorMessage.value = null
        _validationState.value = null
    }

    private fun fetchPosts() {
        firestore.collection("forum_posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(ForumPost::class.java)?.copy(id = doc.id)
                    }
                    _posts.value = list
                }
            }
    }

    fun createPost(content: String, onSuccess: () -> Unit) {
        val uid = auth.currentUser?.uid ?: return

        resetValidationState()
        _isValidating.value = true

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.instance.checkToxicity(PredictionRequest(content))
                }

                if (response.is_toxic) {
                    _isToxicDetected.value = true
                    _validationState.value = "Postingan ditolak! Mengandung kata negatif."
                } else {
                    savePostToFirestore(uid, content, onSuccess)
                }
            } catch (e: Exception) {
                _errorMessage.value = "Gagal koneksi AI: ${e.message}"
            } finally {
                _isValidating.value = false
            }
        }
    }

    private fun savePostToFirestore(uid: String, content: String, onSuccess: () -> Unit) {
        firestore.collection("users").document(uid).get().addOnSuccessListener { doc ->
            val user = doc.toObject(User::class.java)
            val newPost = ForumPost(
                userId = uid,
                username = user?.username ?: "User",
                userPhotoUrl = user?.photoUrl ?: "",
                content = content,
                timestamp = System.currentTimeMillis()
            )
            firestore.collection("forum_posts").add(newPost)
                .addOnSuccessListener {
                    _validationState.value = "Berhasil diposting!"
                    onSuccess()
                }
        }
    }

    fun updatePost(postId: String, newContent: String, onSuccess: () -> Unit) {
        resetValidationState()
        _isValidating.value = true

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.instance.checkToxicity(PredictionRequest(newContent))
                }

                if (response.is_toxic) {
                    _isToxicDetected.value = true
                    _validationState.value = "Edit ditolak! Kata-kata tidak pantas."
                } else {
                    firestore.collection("forum_posts").document(postId)
                        .update("content", newContent)
                        .addOnSuccessListener {
                            _validationState.value = "Postingan diperbarui!"
                            onSuccess()
                        }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Gagal koneksi AI: ${e.message}"
            } finally {
                _isValidating.value = false
            }
        }
    }

    fun sendComment(postId: String, content: String, onSuccess: () -> Unit) {
        val uid = auth.currentUser?.uid ?: return

        resetValidationState()
        _isValidating.value = true

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.instance.checkToxicity(PredictionRequest(content))
                }

                if (response.is_toxic) {
                    _isToxicDetected.value = true
                    _validationState.value = "Komentar Toxic ditolak!"
                } else {
                    saveCommentToFirestore(uid, postId, content, onSuccess)
                }
            } catch (e: Exception) {
                _errorMessage.value = "Gagal koneksi AI: ${e.message}"
            } finally {
                _isValidating.value = false
            }
        }
    }

    private fun saveCommentToFirestore(uid: String, postId: String, content: String, onSuccess: () -> Unit) {
        firestore.collection("users").document(uid).get().addOnSuccessListener { doc ->
            val user = doc.toObject(User::class.java)
            val newComment = Comment(
                userId = uid,
                username = user?.username ?: "User",
                userPhotoUrl = user?.photoUrl ?: "",
                content = content,
                timestamp = System.currentTimeMillis()
            )
            firestore.collection("forum_posts").document(postId)
                .collection("comments").add(newComment)
                .addOnSuccessListener {
                    firestore.collection("forum_posts").document(postId)
                        .update("commentCount", FieldValue.increment(1))
                    _validationState.value = "Komentar terkirim!"
                    onSuccess()
                }
        }
    }

    fun fetchComments(postId: String) {
        _comments.value = emptyList()
        firestore.collection("forum_posts").document(postId).collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    _comments.value = snapshot.documents.mapNotNull { it.toObject(Comment::class.java)?.copy(id = it.id) }
                }
            }
    }

    fun deletePost(postId: String) {
        firestore.collection("forum_posts").document(postId).delete()
    }

    fun toggleLike(post: ForumPost) {
        val uid = auth.currentUser?.uid ?: return
        val postRef = firestore.collection("forum_posts").document(post.id)
        if (post.likes.contains(uid)) postRef.update("likes", FieldValue.arrayRemove(uid))
        else postRef.update("likes", FieldValue.arrayUnion(uid))
    }

    fun deleteComment(postId: String, commentId: String) {
        firestore.collection("forum_posts").document(postId).collection("comments").document(commentId).delete()
            .addOnSuccessListener { firestore.collection("forum_posts").document(postId).update("commentCount", FieldValue.increment(-1)) }
    }

    fun updateComment(postId: String, commentId: String, newContent: String) {
        firestore.collection("forum_posts").document(postId).collection("comments").document(commentId).update("content", newContent)
    }

    fun getRelativeTime(timestamp: Long): String {
        val diff = System.currentTimeMillis() - timestamp
        return when {
            diff < TimeUnit.MINUTES.toMillis(1) -> "Baru saja"
            diff < TimeUnit.HOURS.toMillis(1) -> "${TimeUnit.MILLISECONDS.toMinutes(diff)}m"
            diff < TimeUnit.DAYS.toMillis(1) -> "${TimeUnit.MILLISECONDS.toHours(diff)}j"
            else -> "${TimeUnit.MILLISECONDS.toDays(diff)}h"
        }
    }
}