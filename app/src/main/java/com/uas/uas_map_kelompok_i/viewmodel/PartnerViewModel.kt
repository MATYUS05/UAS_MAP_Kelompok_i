package com.uas.uas_map_kelompok_i.viewmodel

import android.content.Context
import android.content.SharedPreferences
import android.widget.Toast
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.uas.uas_map_kelompok_i.model.PartnerPost
import com.uas.uas_map_kelompok_i.model.Schedule
import com.uas.uas_map_kelompok_i.model.User
import com.uas.uas_map_kelompok_i.utils.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PartnerViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val _partners = MutableStateFlow<List<PartnerPost>>(emptyList())
    val partners = _partners.asStateFlow()
    private val requestCountCache = mutableMapOf<String, Int>()
    private var isFirstLoad = true
    private var appContext: Context? = null

    fun setContext(context: Context) {
        this.appContext = context.applicationContext
        NotificationHelper.createNotificationChannel(this.appContext!!)
    }

    init {
        fetchPartners()
    }

    private fun addToSchedule(userId: String, post: PartnerPost, status: String) {
        val timePart = if (post.schedule.contains(",")) {
            post.schedule.split(",").last().trim()
        } else {
            post.schedule
        }

        val newSchedule = Schedule(
            userId = userId,
            activityName = post.sport,
            day = post.schedule,
            time = timePart,
            isCompleted = false,
            partnerPostId = post.id,
            status = status
        )

        firestore.collection("schedules").add(newSchedule)
    }

    private fun removeFromSchedule(userId: String, postId: String) {
        firestore.collection("schedules")
            .whereEqualTo("userId", userId)
            .whereEqualTo("partnerPostId", postId)
            .get()
            .addOnSuccessListener { documents ->
                for (doc in documents) doc.reference.delete()
            }
    }

    private fun isSpamming(postId: String): Boolean {
        if (appContext == null) return false
        val prefs = appContext!!.getSharedPreferences("fitmate_cooldown", Context.MODE_PRIVATE)
        val lastActionTime = prefs.getLong("cooldown_$postId", 0L)
        val currentTime = System.currentTimeMillis()
        val cooldown = 60000L

        if (currentTime - lastActionTime < cooldown) {
            val sisa = (cooldown - (currentTime - lastActionTime)) / 1000
            Toast.makeText(appContext, "Tunggu $sisa detik lagi.", Toast.LENGTH_SHORT).show()
            return true
        }
        return false
    }

    private fun setCooldown(postId: String) {
        if (appContext == null) return
        val prefs = appContext!!.getSharedPreferences("fitmate_cooldown", Context.MODE_PRIVATE)
        prefs.edit().putLong("cooldown_$postId", System.currentTimeMillis()).apply()
    }

    private fun fetchPartners() {
        firestore.collection("partners")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull {
                        it.toObject(PartnerPost::class.java)?.copy(id = it.id)
                    }
                    _partners.value = list

                    val currentUid = auth.currentUser?.uid ?: ""
                    if (!isFirstLoad && appContext != null && currentUid.isNotEmpty()) {
                        checkNotifications(list, currentUid)
                    }

                    list.forEach { post -> requestCountCache[post.id] = post.requests.size }
                    isFirstLoad = false
                }
            }
    }

    private fun checkNotifications(newList: List<PartnerPost>, currentUserId: String) {
        newList.forEach { post ->
            val oldCount = requestCountCache[post.id] ?: 0
            if (post.userId == currentUserId && post.requests.size > oldCount) {
                NotificationHelper.showNotification(appContext!!, "Permintaan Bergabung!", "Seseorang ingin join di: ${post.sport}")
            }
        }
    }

    fun joinPartner(post: PartnerPost) {
        if (isSpamming(post.id)) return
        val uid = auth.currentUser?.uid ?: return

        firestore.collection("partners").document(post.id)
            .update("participants", FieldValue.arrayUnion(uid))
            .addOnSuccessListener { addToSchedule(uid, post, "Open") }
    }

    fun requestJoin(post: PartnerPost) {
        if (isSpamming(post.id)) return
        val uid = auth.currentUser?.uid ?: return

        firestore.collection("partners").document(post.id)
            .update("requests", FieldValue.arrayUnion(uid))
            .addOnSuccessListener { addToSchedule(uid, post, "Pending") }
    }

    fun cancelRequest(post: PartnerPost) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("partners").document(post.id)
            .update("requests", FieldValue.arrayRemove(uid))
            .addOnSuccessListener {
                setCooldown(post.id)
                removeFromSchedule(uid, post.id)
            }
    }

    fun leavePartner(post: PartnerPost) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("partners").document(post.id)
            .update("participants", FieldValue.arrayRemove(uid))
            .addOnSuccessListener {
                setCooldown(post.id)
                removeFromSchedule(uid, post.id)
            }
    }

    fun approveRequest(post: PartnerPost, userIdToApprove: String) {
        val postRef = firestore.collection("partners").document(post.id)
        firestore.runTransaction { t ->
            t.update(postRef, "requests", FieldValue.arrayRemove(userIdToApprove))
            t.update(postRef, "participants", FieldValue.arrayUnion(userIdToApprove))
        }.addOnSuccessListener { addToSchedule(userIdToApprove, post, "Open") }
    }

    fun createPartnerPost(sport: String, schedule: String, address: String, lat: Double, lng: Double, max: Int, autoJoin: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).get().addOnSuccessListener { doc ->
            val user = doc.toObject(User::class.java) ?: User()
            val newPost = PartnerPost(
                userId = uid, username = user.username, userPhotoUrl = user.photoUrl,
                sport = sport, schedule = schedule, locationAddress = address, latitude = lat, longitude = lng,
                participants = listOf(uid), requests = emptyList(), rejectedUsers = emptyList(),
                maxParticipants = max, autoJoin = autoJoin,
                note = if (autoJoin) "Langsung join" else "Perlu approval",
                status = "Open"
            )
            firestore.collection("partners").add(newPost).addOnSuccessListener { ref ->
                addToSchedule(uid, newPost.copy(id = ref.id), "Pribadi")
            }
        }
    }

    fun deletePartner(postId: String) {
        firestore.collection("partners").document(postId).delete()
        val uid = auth.currentUser?.uid ?: return
        removeFromSchedule(uid, postId)
    }

    fun updatePartner(post: PartnerPost) {
        firestore.collection("partners").document(post.id).set(post)
    }

    fun rejectRequest(postId: String, userIdToReject: String) {
        val postRef = firestore.collection("partners").document(postId)
        firestore.runTransaction { t ->
            t.update(postRef, "requests", FieldValue.arrayRemove(userIdToReject))
            t.update(postRef, "rejectedUsers", FieldValue.arrayUnion(userIdToReject))
        }.addOnSuccessListener { removeFromSchedule(userIdToReject, postId) }
    }

    fun getUserInfo(userId: String, onResult: (User) -> Unit) {
        firestore.collection("users").document(userId).get().addOnSuccessListener { doc ->
            doc.toObject(User::class.java)?.let { onResult(it) }
        }
    }

    fun getParticipantsInfo(userIds: List<String>, onResult: (List<User>) -> Unit) {
        if (userIds.isEmpty()) { onResult(emptyList()); return }
        firestore.collection("users").whereIn(FieldPath.documentId(), userIds.take(10)).get()
            .addOnSuccessListener { docs ->
                onResult(docs.mapNotNull { it.toObject(User::class.java) })
            }
    }

}