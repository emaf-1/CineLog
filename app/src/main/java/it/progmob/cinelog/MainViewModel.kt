package it.progmob.cinelog

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class MainViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private var roleListener: ListenerRegistration? = null

    private val _userRole = MutableLiveData<String>("guest")
    val userRole: LiveData<String> = _userRole

    fun observeUserRole() {
        roleListener?.remove()
        val uid = auth.currentUser?.uid
        if (uid == null) {
            _userRole.value = "guest"
            return
        }

        roleListener = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) {
                    _userRole.value = "user"
                    return@addSnapshotListener
                }
                _userRole.value = snapshot.getString("role") ?: "user"
            }
    }

    override fun onCleared() {
        super.onCleared()
        roleListener?.remove()
    }
}