package student.projects.ninjagame

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity2 : AppCompatActivity() {

    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        loadLanguage()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        // Find the GameView in XML
        gameView = findViewById(R.id.gameView)

        // Pass this activity to GameView for safe dialogs
        gameView.setActivity(this)
    }

    override fun onResume() {
        super.onResume()
        gameView.resumeGame() // Resume game loop
    }

    override fun onPause() {
        gameView.pauseGame() // Pause game loop
        super.onPause()
    }
}
