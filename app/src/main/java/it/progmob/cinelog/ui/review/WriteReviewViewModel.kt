package it.progmob.cinelog.ui.review

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import it.progmob.cinelog.model.Review
import it.progmob.cinelog.model.UserRepository

class WriteReviewViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    val rating = MutableLiveData(5)
    val reviewText = MutableLiveData("")

    private val _isSubmitting = MutableLiveData(false)
    val isSubmitting: LiveData<Boolean> = _isSubmitting

    fun publishReview(
        contentId: String,
        fallbackUserName: String,
        onEmptyText: () -> Unit,
        onComplete: (Boolean) -> Unit
    ) {
        val text = reviewText.value?.trim().orEmpty()
        if (text.isEmpty()) {
            onEmptyText()
            return
        }

        val uid = UserRepository.getCurrentUid() ?: return
        val currentRating = rating.value ?: 5
        _isSubmitting.value = true

        db.collection("contents").document(contentId).get()
            .addOnSuccessListener { doc ->
                val contentTitle = doc.getString("title").orEmpty()

                UserRepository.getCurrentUserRole { role ->
                    val kind = if (role == "critica") "c" else "u"
                    val displayName = FirebaseAuth.getInstance().currentUser?.displayName
                        ?.takeIf { it.isNotBlank() } ?: fallbackUserName

                    val review = Review(
                        contentId = contentId,
                        contentTitle = contentTitle,
                        userId = uid,
                        userDisplayName = displayName,
                        kind = kind,
                        rating = currentRating,
                        text = text,
                        hidden = false,
                        createdAt = System.currentTimeMillis()
                    )

                    db.collection("contents").document(contentId)
                        .collection("reviews")
                        .add(review)
                        .addOnSuccessListener {
                            updateAvgRating(contentId, kind)
                            _isSubmitting.value = false
                            onComplete(true)
                        }
                        .addOnFailureListener {
                            _isSubmitting.value = false
                            onComplete(false)
                        }
                }
            }
            .addOnFailureListener {
                _isSubmitting.value = false
                onComplete(false)
            }
    }

    private fun updateAvgRating(contentId: String, kind: String) {
        val reviewsRef = db.collection("contents").document(contentId).collection("reviews")
        reviewsRef.whereEqualTo("kind", kind).get()
            .addOnSuccessListener { result ->
                val ratings = result.documents.mapNotNull { it.getLong("rating")?.toInt() }
                if (ratings.isEmpty()) return@addOnSuccessListener
                val avg = ratings.average()
                val field = if (kind == "c") "avgCriticRating" else "avgUserRating"
                db.collection("contents").document(contentId).update(field, avg)
            }
    }
}