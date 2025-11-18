package student.projects.ninjagame

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import student.projects.ninjagame.LeaderboardRepository
import student.projects.ninjagame.api.Score

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: LeaderboardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        loadLanguage()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        recyclerView = findViewById(R.id.leaderboardRecycler)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = LeaderboardAdapter(emptyList())
        recyclerView.adapter = adapter

        loadLeaderboard()
    }

    private fun loadLeaderboard() {
        LeaderboardRepository.getTopScores(
            onResult = { scores: List<Score> ->
                adapter.updateData(scores)
            },
            onError = { error ->
                Toast.makeText(this, "Failed to load leaderboard: $error", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
