package it.progmob.cinelog.ui.propose

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import it.progmob.cinelog.model.Content

class ProposeViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _myProposals = MutableLiveData<List<Content>>()
    val myProposals: LiveData<List<Content>> = _myProposals

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadMyProposals() {
        val uid = auth.currentUser?.uid ?: return
        _isLoading.value = true

        db.collection("contents")
            .whereEqualTo("proposedBy", uid)
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.mapNotNull { doc ->
                    doc.toObject(Content::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.createdAt }
                _myProposals.value = list
                _isLoading.value = false
            }
            .addOnFailureListener {
                _myProposals.value = emptyList()
                _isLoading.value = false
            }
    }

    fun submitProposal(
        title: String,
        kind: String,
        genre: String,
        release: String,
        director: String,
        posterUrl: String,
        synopsis: String,
        onComplete: (Boolean) -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: return
        val docRef = db.collection("contents").document()

        val proposal = Content(
            id = docRef.id,
            title = title,
            kind = kind,
            release = release,
            synopsis = synopsis,
            genre = genre,
            director = director,
            posterUrl = posterUrl,
            status = "pending",
            proposedBy = uid,
            createdAt = System.currentTimeMillis()
        )

        docRef.set(proposal)
            .addOnSuccessListener {
                loadMyProposals()
                onComplete(true)
            }
            .addOnFailureListener {
                onComplete(false)
            }
    }
}