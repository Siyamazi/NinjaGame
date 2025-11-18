package student.projects.ninjagame

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import student.projects.ninjagame.api.Score

object LeaderboardRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private const val COLLECTION_NAME = "leaderboard"

    // Save current user's score
    fun submitScore(scoreValue: Int, onComplete: (Boolean, String?) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        val username = user?.displayName ?: "Anonymous Ninja"

        val score = Score(
            username = username,
            score = scoreValue,
            timestamp = System.currentTimeMillis()
        )

        db.collection(COLLECTION_NAME)
            .add(score)
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { e -> onComplete(false, e.message) }
    }

    // Load top 20 scores
    fun getTopScores(onResult: (List<Score>) -> Unit, onError: (String) -> Unit) {
        db.collection(COLLECTION_NAME)
            .orderBy("score", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(20)
            .get()
            .addOnSuccessListener { snapshot ->
                val scores = snapshot.toObjects(Score::class.java)
                onResult(scores)
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Unknown error")
            }
    }
}
