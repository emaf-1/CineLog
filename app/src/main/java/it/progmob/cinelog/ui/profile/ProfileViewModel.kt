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

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _reviews = MutableLiveData<List<Review>>(emptyList())
    val reviews: LiveData<List<Review>> = _reviews

    private val _isGuest = MutableLiveData<Boolean>()
    val isGuest: LiveData<Boolean> = _isGuest

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadProfileData() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _isGuest.value = true
            _user.value = null
            _reviews.value = emptyList()
            return
        }

        _isGuest.value = false
        loadUser(currentUser.uid, currentUser.displayName, currentUser.email)
        loadUserReviews(currentUser.uid)
    }

    private fun loadUser(uid: String, fallbackName: String?, fallbackEmail: String?) {
        _isLoading.value = true
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val loadedUser = doc.toObject(User::class.java) ?: User(
                    uid = uid,
                    displayName = fallbackName.orEmpty(),
                    email = fallbackEmail.orEmpty()
                )
                _user.value = loadedUser
                _isLoading.value = false
            }
            .addOnFailureListener {
                _user.value = User(
                    uid = uid,
                    displayName = fallbackName.orEmpty(),
                    email = fallbackEmail.orEmpty()
                )
                _isLoading.value = false
            }
    }

    fun loadUserReviews(uid: String? = auth.currentUser?.uid) {
        if (uid == null) return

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

    fun deleteReview(review: Review) {
        if (review.contentId.isBlank() || review.id.isBlank()) return

        db.collection("contents").document(review.contentId)
            .collection("reviews").document(review.id)
            .delete()
            .addOnSuccessListener {
                loadUserReviews()
            }
    }
}