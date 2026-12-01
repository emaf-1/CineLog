package it.progmob.cinelog.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import it.progmob.cinelog.model.Content
import it.progmob.cinelog.model.Review

class DetailViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _content = MutableLiveData<Content>()
    val content: LiveData<Content> = _content

    private val _reviews = MutableLiveData<List<Review>>()
    val reviews: LiveData<List<Review>> = _reviews

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private var currentKindFilter: String = "all" // "all", "u", "c"

    fun loadContent(contentId: String) {
        db.collection("contents").document(contentId).get()
            .addOnSuccessListener { doc ->
                val c = doc.toObject(Content::class.java)
                if (c != null) _content.value = c!!.copy(id = doc.id)
            }
    }

    fun loadReviews(contentId: String) {
        _isLoading.value = true
        db.collection("contents").document(contentId)
            .collection("reviews")
            .whereEqualTo("isHidden", false)
            .get()
            .addOnSuccessListener { result ->
                var list = result.toObjects(Review::class.java)
                if (currentKindFilter != "all") {
                    list = list.filter { it.kind == currentKindFilter }
                }
                _reviews.value = list.sortedByDescending { it.createdAt }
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
}