package it.progmob.cinelog.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import it.progmob.cinelog.model.Content
import it.progmob.cinelog.model.Review
import java.util.Locale

class DetailViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _content = MutableLiveData<Content>()
    val content: LiveData<Content> = _content

    private val _reviews = MutableLiveData<List<Review>>()
    val reviews: LiveData<List<Review>> = _reviews

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private var currentKindFilter: String = "all"

    fun loadContent(contentId: String) {
        db.collection("contents").document(contentId).get()
            .addOnSuccessListener { doc ->
                val c = doc.toObject(Content::class.java)
                if (c != null) _content.value = c.copy(id = doc.id)
            }
    }

    fun loadReviews(contentId: String) {
        _isLoading.value = true
        db.collection("contents").document(contentId)
            .collection("reviews")
            .whereEqualTo("hidden", false)
            .get()
            .addOnSuccessListener { result ->
                val allReviews = result.documents.mapNotNull { doc ->
                    doc.toObject(Review::class.java)?.copy(id = doc.id)
                }

                val userReviews = allReviews.filter { it.kind != "c" }
                val criticReviews = allReviews.filter { it.kind == "c" }

                val realUserAvg = if (userReviews.isEmpty()) {
                    0.0
                } else {
                    String.format(Locale.US, "%.1f", userReviews.map { it.rating }.average()).toDouble()
                }

                val realCriticAvg = if (criticReviews.isEmpty()) {
                    0.0
                } else {
                    String.format(Locale.US, "%.1f", criticReviews.map { it.rating }.average()).toDouble()
                }

                _content.value?.let { currentContent ->
                    if (currentContent.avgUserRating != realUserAvg || currentContent.avgCriticRating != realCriticAvg) {
                        _content.value = currentContent.copy(
                            avgUserRating = realUserAvg,
                            avgCriticRating = realCriticAvg
                        )
                        db.collection("contents").document(contentId).update(
                            mapOf(
                                "avgUserRating" to realUserAvg,
                                "avgCriticRating" to realCriticAvg
                            )
                        )
                    }
                }

                var filteredList = allReviews
                if (currentKindFilter != "all") {
                    filteredList = filteredList.filter { it.kind == currentKindFilter }
                }
                _reviews.value = filteredList.sortedByDescending { it.createdAt }
                _isLoading.value = false
            }
            .addOnFailureListener {
                _reviews.value = emptyList()
                _isLoading.value = false
            }
    }

    fun setReviewKindFilter(kind: String, contentId: String) {
        currentKindFilter = kind
        loadReviews(contentId)
    }

    fun reportReview(contentId: String, reviewId: String, onSuccess: () -> Unit) {
        if (reviewId.isBlank()) return
        db.collection("contents").document(contentId)
            .collection("reviews").document(reviewId)
            .update("reported", true)
            .addOnSuccessListener {
                loadReviews(contentId)
                onSuccess()
            }
    }
}