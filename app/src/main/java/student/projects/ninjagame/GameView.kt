package student.projects.ninjagame

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import student.projects.ninjagame.api.Score

class GameView(context: Context, attrs: AttributeSet? = null) :
    SurfaceView(context, attrs), SurfaceHolder.Callback, Runnable {

    private var thread: Thread? = null
    @Volatile private var isPlaying = false
    private val paint = Paint()

    private val ninja = Ninja(context)
    private val obstacles = mutableListOf<Obstacle>()
    private var floorY = 0f
    private var screenWidth = 0f
    private var screenHeight = 0f

    var score = 0
    private var gameOver = false
    private var gameOverDialogShown = false
    private var scoreSubmitted = false   // ⭐ prevents double submissions

    private var activity: Activity? = null

    private val background: Bitmap =
        BitmapFactory.decodeResource(context.resources, R.drawable.skyyy)
    private lateinit var scaledBackground: Bitmap

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    fun setActivity(activity: Activity) { this.activity = activity }

    override fun surfaceCreated(holder: SurfaceHolder) {
        screenWidth = width.toFloat()
        screenHeight = height.toFloat()
        floorY = screenHeight - 200f

        scaledBackground = Bitmap.createScaledBitmap(background, screenWidth.toInt(), screenHeight.toInt(), false)

        resetGame()
        startThread()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}
    override fun surfaceDestroyed(holder: SurfaceHolder) { stopThread() }

    private fun startThread() {
        isPlaying = true
        thread = Thread(this)
        thread?.start()
    }

    private fun stopThread() {
        isPlaying = false
        try { thread?.join() } catch (e: InterruptedException) { e.printStackTrace() }
    }

    override fun run() {
        while (isPlaying) {
            if (!gameOver) update()
            drawGame()
            sleep()
        }
    }

    private fun update() {
        ninja.update(floorY)

        for (obstacle in obstacles) {
            obstacle.update(screenWidth)

            // Add score when ninja jumps over obstacle
            if (!obstacle.passed && ninja.x > obstacle.x + obstacle.obstacleWidth) {
                score += 10
                obstacle.passed = true
            }

            // Collision → GAME OVER
            val ninjaRect = ninja.getCollisionShape()
            val obstacleRect = obstacle.getCollisionShape()

            if (Rect.intersects(ninjaRect, obstacleRect) && !gameOverDialogShown) {
                gameOver = true
                isPlaying = false

                // ⭐ Submit score to Firebase leaderboard
                submitScoreToFirebase(score)

                // Show game over popup
                showGameOverDialog()
            }
        }
    }

    // ⭐ FIREBASE SCORE SUBMISSION
    private fun submitScoreToFirebase(finalScore: Int) {
        if (scoreSubmitted) return   // avoid duplicates
        scoreSubmitted = true

        val user = FirebaseAuth.getInstance().currentUser
        val username = user?.displayName ?: "Anonymous Ninja"

        val scoreData = Score(
            username = username,
            score = finalScore,
            timestamp = System.currentTimeMillis()
        )

        val db = FirebaseFirestore.getInstance()

        db.collection("leaderboard")
            .add(scoreData)
            .addOnSuccessListener {
                activity?.runOnUiThread {
                    Toast.makeText(context, "Score added to leaderboard!", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                activity?.runOnUiThread {
                    Toast.makeText(context, "Failed to submit score: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun drawGame() {
        if (!holder.surface.isValid) return
        val canvas: Canvas = holder.lockCanvas()

        // Background
        canvas.drawBitmap(scaledBackground, 0f, 0f, paint)

        // Ground
        paint.color = android.graphics.Color.rgb(100, 50, 0)
        canvas.drawRect(0f, floorY, screenWidth, screenHeight, paint)

        // Ninja
        ninja.draw(canvas, paint)

        // Obstacles
        for (obstacle in obstacles) {
            obstacle.draw(canvas, paint)
        }

        // Score
        paint.color = android.graphics.Color.BLACK
        paint.textSize = 60f
        canvas.drawText("Score: $score", 50f, 100f, paint)

        holder.unlockCanvasAndPost(canvas)
    }

    private fun sleep() {
        try { Thread.sleep(17) } catch (e: InterruptedException) { e.printStackTrace() }
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (!gameOver && event?.action == MotionEvent.ACTION_DOWN) {
            ninja.jump()
        }
        return true
    }

    private fun resetGame() {
        score = 0
        gameOver = false
        gameOverDialogShown = false
        scoreSubmitted = false  // allow score submission again

        obstacles.clear()
        obstacles.add(Obstacle(context, screenWidth + 100f, floorY))
        obstacles.add(Obstacle(context, screenWidth + 600f, floorY))
        obstacles.add(Obstacle(context, screenWidth + 1200f, floorY))

        ninja.x = 100f
        ninja.y = 0f
        ninja.resetJumps()
    }

    private fun showGameOverDialog() {
        val activitySafe = activity ?: return

        activitySafe.runOnUiThread {
            if (gameOverDialogShown) return@runOnUiThread
            gameOverDialogShown = true

            AlertDialog.Builder(activitySafe)
                .setTitle("Game Over")
                .setMessage("Your score: $score")
                .setCancelable(false)
                .setPositiveButton("Play Again") { _, _ ->
                    resetGame()
                    startThread()
                }
                .setNegativeButton("Return to Menu") { _, _ ->
                    val intent = Intent(activitySafe, MainActivity::class.java)
                    activitySafe.startActivity(intent)
                    activitySafe.finish()
                }
                .setNeutralButton("View Leaderboard") { _, _ ->
                    val intent = Intent(activitySafe, LeaderboardActivity::class.java)
                    activitySafe.startActivity(intent)
                }
                .show()
        }
    }

    fun resumeGame() { if (!gameOver) startThread() }
    fun pauseGame() { stopThread() }
}
