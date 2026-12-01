package it.progmob.cinelog.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import it.progmob.cinelog.model.Review
import it.progmob.cinelog.model.User

class ProfileViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _user = MutableLiveData<User>()
    val user: LiveData<User> = _user

    private val _reviews = MutableLiveData<List<Review>>()
    val reviews: LiveData<List<Review>> = _reviews

    fun loadUser() {
        val currentUser = auth.currentUser ?: return
        db.collection("users").document(currentUser.uid).get()
            .addOnSuccessListener { doc ->
                val u = doc.toObject(User::class.java) ?: User(
                    uid = currentUser.uid,
                    displayName = currentUser.displayName ?: "",
                    email = currentUser.email ?: ""
                )
                _user.value = u
            }
    }

    fun loadUserReviews() {
        val uid = auth.currentUser?.uid ?: return

        db.collectionGroup("reviews")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.mapNotNull { doc ->
                    val contentIdFromPath = doc.reference.parent.parent?.id.orEmpty()
                    doc.toObject(Review::class.java)?.copy(
                        id = doc.id,
                        contentId = contentIdFromPath
                    )
                }.sortedByDescending { it.createdAt }
                _reviews.value = list
            }
            .addOnFailureListener {
                _reviews.value = emptyList()
            }
    }

    fun deleteReview(review: Review, onSuccess: (() -> Unit)? = null) {
        if (review.contentId.isBlank() || review.id.isBlank()) return
        db.collection("contents").document(review.contentId)
            .collection("reviews").document(review.id)
            .delete()
            .addOnSuccessListener {
                if (onSuccess != null) {
                    onSuccess.invoke()
                } else {
                    loadUserReviews()
                }
            }
    }
}