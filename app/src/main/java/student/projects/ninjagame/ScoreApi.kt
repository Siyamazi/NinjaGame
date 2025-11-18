package student.projects.ninjagame.api

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ScoreApi {

    @POST("scores") // endpoint to save score
    fun submitScore(@Body score: Score): Call<Void>

    @GET("scores") // endpoint to get leaderboard
    fun getLeaderboard(): Call<List<Score>>
}
