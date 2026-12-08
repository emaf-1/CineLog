package it.progmob.cinelog.ui.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import it.progmob.cinelog.model.Content
import it.progmob.cinelog.model.Review
import it.progmob.cinelog.model.User

class AdminViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _pendingProposals = MutableLiveData<List<Content>>()
    val pendingProposals: LiveData<List<Content>> = _pendingProposals

    private val _reportedReviews = MutableLiveData<List<Review>>()
    val reportedReviews: LiveData<List<Review>> = _reportedReviews

    private val _hiddenReviews = MutableLiveData<List<Review>>()
    val hiddenReviews: LiveData<List<Review>> = _hiddenReviews

    private val _users = MutableLiveData<List<User>>()
    val users: LiveData<List<User>> = _users

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadPendingProposals() {
        _isLoading.value = true
        db.collection("contents")
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.mapNotNull { doc ->
                    doc.toObject(Content::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.createdAt }
                _pendingProposals.value = list
                _isLoading.value = false
            }
            .addOnFailureListener {
                _pendingProposals.value = emptyList()
                _isLoading.value = false
            }
    }

    fun approveProposal(content: Content, onDone: () -> Unit) {
        db.collection("contents").document(content.id)
            .update("status", "approved")
            .addOnSuccessListener {
                loadPendingProposals()
                onDone()
            }
    }

    fun rejectProposal(content: Content, onDone: () -> Unit) {
        db.collection("contents").document(content.id)
            .delete()
            .addOnSuccessListener {
                loadPendingProposals()
                onDone()
            }
    }

    fun loadReportedReviews() {
        _isLoading.value = true
        db.collectionGroup("reviews")
            .whereEqualTo("reported", true)
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.mapNotNull { doc ->
                    val contentIdFromPath = doc.reference.parent.parent?.id.orEmpty()
                    doc.toObject(Review::class.java)?.copy(
                        id = doc.id,
                        contentId = contentIdFromPath
                    )
                }.filter { !it.hidden }
                    .sortedByDescending { it.createdAt }

                _reportedReviews.value = list
                _isLoading.value = false
            }
            .addOnFailureListener {
                _reportedReviews.value = emptyList()
                _isLoading.value = false
            }
    }

    fun hideReview(review: Review, onDone: () -> Unit) {
        db.collection("contents").document(review.contentId)
            .collection("reviews").document(review.id)
            .update(
                mapOf(
                    "hidden" to true,
                    "reported" to false
                )
            )
            .addOnSuccessListener {
                loadReportedReviews()
                onDone()
            }
    }

    fun ignoreReport(review: Review, onDone: () -> Unit) {
        db.collection("contents").document(review.contentId)
            .collection("reviews").document(review.id)
            .update("reported", false)
            .addOnSuccessListener {
                loadReportedReviews()
                onDone()
            }
    }

    fun loadHiddenReviews() {
        _isLoading.value = true
        db.collectionGroup("reviews")
            .whereEqualTo("hidden", true)
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.mapNotNull { doc ->
                    val contentIdFromPath = doc.reference.parent.parent?.id.orEmpty()
                    doc.toObject(Review::class.java)?.copy(
                        id = doc.id,
                        contentId = contentIdFromPath
                    )
                }.sortedByDescending { it.createdAt }

                _hiddenReviews.value = list
                _isLoading.value = false
            }
            .addOnFailureListener {
                _hiddenReviews.value = emptyList()
                _isLoading.value = false
            }
    }

    fun restoreReview(review: Review, onDone: () -> Unit) {
        db.collection("contents").document(review.contentId)
            .collection("reviews").document(review.id)
            .update("hidden", false)
            .addOnSuccessListener {
                loadHiddenReviews()
                onDone()
            }
    }

    fun loadUsers() {
        _isLoading.value = true
        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.mapNotNull { doc ->
                    doc.toObject(User::class.java)?.copy(uid = doc.id)
                }.sortedBy { it.displayName.lowercase() }
                _users.value = list
                _isLoading.value = false
            }
            .addOnFailureListener {
                _users.value = emptyList()
                _isLoading.value = false
            }
    }

    fun toggleUserRole(user: User, onDone: (String) -> Unit) {
        if (user.role == "admin") return
        val newRole = if (user.role == "critica") "user" else "critica"
        db.collection("users").document(user.uid)
            .update("role", newRole)
            .addOnSuccessListener {
                loadUsers()
                onDone(newRole)
            }
    }
}