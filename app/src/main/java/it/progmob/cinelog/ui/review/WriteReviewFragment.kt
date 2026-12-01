package it.progmob.cinelog.ui.review

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.firestore.FirebaseFirestore
import it.progmob.cinelog.R
import it.progmob.cinelog.model.Review
import it.progmob.cinelog.model.UserRepository

class WriteReviewFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var contentId: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_write_review, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        contentId = arguments?.getString("contentId") ?: return

        val ratingLabel = view.findViewById<TextView>(R.id.rating_label)
        val seekBar = view.findViewById<SeekBar>(R.id.seekbar_rating)
        val editText = view.findViewById<EditText>(R.id.edit_review_text)
        val btnSubmit = view.findViewById<Button>(R.id.btn_submit_review)

        seekBar.max = 10
        seekBar.progress = 5
        ratingLabel.text = "Voto: 5"

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                ratingLabel.text = "Voto: $progress"
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        btnSubmit.setOnClickListener {
            val text = editText.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(requireContext(), "Scrivi una recensione", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val uid = UserRepository.getCurrentUid() ?: return@setOnClickListener
            val rating = seekBar.progress

            db.collection("contents").document(contentId).get()
                .addOnSuccessListener { doc ->
                    val contentTitle = doc.getString("title") ?: ""

                    UserRepository.getCurrentUserRole { role ->
                        val kind = if (role == "critica") "c" else "u"
                        val displayName = com.google.firebase.auth.FirebaseAuth
                            .getInstance().currentUser?.displayName ?: "Utente"

                        val review = Review(
                            contentId = contentId,
                            contentTitle = contentTitle,
                            userId = uid,
                            userDisplayName = displayName,
                            kind = kind,
                            rating = rating,
                            text = text,
                            hidden = false,
                            createdAt = System.currentTimeMillis()
                        )

                        db.collection("contents").document(contentId)
                            .collection("reviews")
                            .add(review)
                            .addOnSuccessListener {
                                updateAvgRating(contentId, kind)
                                Toast.makeText(requireContext(), "Recensione pubblicata!", Toast.LENGTH_SHORT).show()
                                findNavController().popBackStack()
                            }
                            .addOnFailureListener {
                                Toast.makeText(requireContext(), "Errore, riprova", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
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