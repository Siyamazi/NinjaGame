package student.projects.ninjagame

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import student.projects.ninjagame.api.Score

class LeaderboardAdapter(
    private var scores: List<Score>
) : RecyclerView.Adapter<LeaderboardAdapter.ScoreViewHolder>() {

    class ScoreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rankText: TextView = itemView.findViewById(R.id.rankText)
        val nameText: TextView = itemView.findViewById(R.id.nameText)
        val scoreText: TextView = itemView.findViewById(R.id.scoreText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_score, parent, false)
        return ScoreViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScoreViewHolder, position: Int) {
        val score = scores[position]
        holder.rankText.text = (position + 1).toString()
        holder.nameText.text = score.username
        holder.scoreText.text = score.score.toString()
    }

    override fun getItemCount(): Int = scores.size

    fun updateData(newScores: List<Score>) {
        scores = newScores
        notifyDataSetChanged()
    }
}
