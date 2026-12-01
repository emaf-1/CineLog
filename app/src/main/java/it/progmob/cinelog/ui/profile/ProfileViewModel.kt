package it.progmob.cinelog.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import it.progmob.cinelog.model.Review
import it.progmob.cinelog.model.User
import it.progmob.cinelog.model.UserRepository

class ProfileViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _user = MutableLiveData<User>()
    val user: LiveData<User> = _user

    private val _reviews = MutableLiveData<List<Review>>()
    val reviews: LiveData<List<Review>> = _reviews

    fun loadUser() {
        val uid = UserRepository.getCurrentUid() ?: return
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val u = doc.toObject(User::class.java)
                if (u != null) _user.value = u
            }
    }

    fun loadUserReviews() {
        val uid = UserRepository.getCurrentUid() ?: return
        db.collectionGroup("reviews")
            .whereEqualTo("userId", uid)
            .whereEqualTo("hidden", false)
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.mapNotNull { doc ->
                    doc.toObject(Review::class.java)?.copy(id = doc.id)
                }
                _reviews.value = list.sortedByDescending { it.createdAt }
            }
            .addOnFailureListener {
                _reviews.value = emptyList()
            }
    }

    fun deleteReview(review: Review, onComplete: () -> Unit) {
        db.collection("contents").document(review.contentId)
            .collection("reviews").document(review.id)
            .delete()
            .addOnSuccessListener { onComplete() }
    }
}