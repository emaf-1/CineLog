package it.progmob.cinelog.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object UserRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun getCurrentUid(): String? = auth.currentUser?.uid

    fun getCurrentUserRole(onResult: (String) -> Unit) {
        val uid = getCurrentUid() ?: run { onResult("user"); return }
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val role = doc.getString("role") ?: "user"
                onResult(role)
            }
            .addOnFailureListener {
                onResult("user")
            }
    }
}