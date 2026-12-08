package it.progmob.cinelog.ui.directors

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import it.progmob.cinelog.adapter.DirectorSummary
import it.progmob.cinelog.model.Content

class DirectorsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private var allApprovedContents: List<Content> = emptyList()
    private var currentQuery: String = ""

    private val _directors = MutableLiveData<List<DirectorSummary>>()
    val directors: LiveData<List<DirectorSummary>> = _directors

    private val _directorContents = MutableLiveData<List<Content>>()
    val directorContents: LiveData<List<Content>> = _directorContents

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadDirectors() {
        _isLoading.value = true
        db.collection("contents")
            .whereEqualTo("status", "approved")
            .get()
            .addOnSuccessListener { result ->
                allApprovedContents = result.documents.mapNotNull { doc ->
                    doc.toObject(Content::class.java)?.copy(id = doc.id)
                }
                applyDirectorFilter()
                _isLoading.value = false
            }
            .addOnFailureListener {
                _directors.value = emptyList()
                _isLoading.value = false
            }
    }

    fun setSearch(query: String) {
        currentQuery = query
        applyDirectorFilter()
    }

    private fun applyDirectorFilter() {
        val grouped = allApprovedContents
            .filter { it.director.isNotBlank() }
            .groupBy { it.director.trim() }
            .map { (director, items) ->
                DirectorSummary(name = director, titlesCount = items.size)
            }
            .filter {
                currentQuery.isBlank() || it.name.contains(currentQuery, ignoreCase = true)
            }
            .sortedBy { it.name.lowercase() }

        _directors.value = grouped
    }

    fun loadContentsByDirector(directorName: String) {
        _isLoading.value = true
        db.collection("contents")
            .whereEqualTo("status", "approved")
            .whereEqualTo("director", directorName)
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.mapNotNull { doc ->
                    doc.toObject(Content::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.release }
                _directorContents.value = list
                _isLoading.value = false
            }
            .addOnFailureListener {
                _directorContents.value = emptyList()
                _isLoading.value = false
            }
    }
}