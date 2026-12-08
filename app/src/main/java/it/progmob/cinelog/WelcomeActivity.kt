package it.progmob.cinelog.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import it.progmob.cinelog.MainActivity
import it.progmob.cinelog.R
import it.progmob.cinelog.databinding.ActivityWelcomeBinding
import it.progmob.cinelog.model.User

class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding

    private val signInLauncher = registerForActivityResult(
        FirebaseAuthUIActivityResultContract()
    ) { res -> onSignInResult(res) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (FirebaseAuth.getInstance().currentUser != null) {
            goToMain()
            return
        }

        binding.btnWelcomeLogin.setOnClickListener {
            launchFirebaseSignIn()
        }

        binding.btnWelcomeGuest.setOnClickListener {
            goToMain()
        }

        if (intent.getBooleanExtra(EXTRA_START_LOGIN, false)) {
            launchFirebaseSignIn()
        }
    }

    private fun launchFirebaseSignIn() {
        val providers = arrayListOf(
            AuthUI.IdpConfig.EmailBuilder().build(),
            AuthUI.IdpConfig.GoogleBuilder().build()
        )
        val signInIntent = AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .setTheme(R.style.Theme_CineLog)
            .build()
        signInLauncher.launch(signInIntent)
    }

    private fun onSignInResult(result: FirebaseAuthUIAuthenticationResult) {
        if (result.resultCode == RESULT_OK) {
            val firebaseUser = FirebaseAuth.getInstance().currentUser ?: return
            val userRef = FirebaseFirestore.getInstance()
                .collection("users")
                .document(firebaseUser.uid)

            userRef.get().addOnSuccessListener { document ->
                if (!document.exists()) {
                    val newUser = User(
                        uid = firebaseUser.uid,
                        displayName = firebaseUser.displayName ?: getString(R.string.default_user_name),
                        email = firebaseUser.email ?: "",
                        role = "user",
                        createdAt = System.currentTimeMillis()
                    )
                    userRef.set(newUser)
                }
                goToMain()
            }
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    companion object {
        const val EXTRA_START_LOGIN = "extra_start_login"
    }
}