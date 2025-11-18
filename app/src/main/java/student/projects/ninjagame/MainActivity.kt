package student.projects.ninjagame

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class MainActivity : AppCompatActivity() {

    private lateinit var mAuth: FirebaseAuth
    private lateinit var mGoogleSignInClient: GoogleSignInClient
    private val TAG = "MainScreen"

    override fun onCreate(savedInstanceState: Bundle?) {
        loadLanguage()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        mAuth = FirebaseAuth.getInstance()
        Log.d(TAG, "FirebaseAuth initialized")

        // Google Sign-In client (for sign-out)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        mGoogleSignInClient = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(this, gso)

        // Display Welcome message
       // val textView: TextView = findViewById(R.id.welcome_message)
        val user = Firebase.auth.currentUser
        val welcomeName = user?.displayName ?: "Player"
       // textView.text = "Welcome, $welcomeName"
        Log.d(TAG, "Welcome message displayed for $welcomeName")

        // Buttons
        findViewById<Button>(R.id.playButton).setOnClickListener {
            Log.d(TAG, "Play button clicked")
            startActivity(Intent(this, MainActivity2::class.java))
        }

        findViewById<Button>(R.id.settingsButton).setOnClickListener {
            Log.d(TAG, "Settings button clicked")
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        findViewById<Button>(R.id.logout_button).setOnClickListener {
            Log.d(TAG, "Logout button clicked")
            signOut()
        }
    }

    private fun signOut() {
        mAuth.signOut()
        mGoogleSignInClient.signOut().addOnCompleteListener(this) {
            Log.d(TAG, "User signed out, returning to MainActivity4")
            startActivity(Intent(this, MainActivity4::class.java))
            finish()
        }
    }
}
