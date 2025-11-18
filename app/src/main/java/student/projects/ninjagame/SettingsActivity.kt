package student.projects.ninjagame

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.util.*

class SettingsActivity : AppCompatActivity() {

    private lateinit var soundSwitch: Switch
    private lateinit var saveButton: Button
    private lateinit var backButton: Button
    private lateinit var languageSpinner: Spinner
    private lateinit var prefs: SharedPreferences

    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false

    override fun onCreate(savedInstanceState: Bundle?) {


        // Load saved language BEFORE setContentView
        loadLanguage()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = getSharedPreferences("game_settings", MODE_PRIVATE)

        soundSwitch = findViewById(R.id.soundSwitch)
        saveButton = findViewById(R.id.saveButton)
        backButton = findViewById(R.id.backButton)
        languageSpinner = findViewById(R.id.languageSpinner)

        // ---------------------------
        //  LANGUAGE SPINNER SETUP
        // ---------------------------
        val languages = arrayOf("English", "isiZulu", "Afrikaans")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        languageSpinner.adapter = adapter

        // Pre-select based on saved preference
        val savedLang = prefs.getString("language", "en")
        languageSpinner.setSelection(
            when (savedLang) {
                "zu" -> 1
                "af" -> 2
                else -> 0
            }
        )

        // ---------------------------
        //  SOUND SWITCH SETUP
        // ---------------------------
        val soundEnabled = prefs.getBoolean("sound_enabled", true)
        soundSwitch.isChecked = soundEnabled

        createNotificationChannel()

        saveButton.setOnClickListener {
            // Save sound setting
            prefs.edit().putBoolean("sound_enabled", soundSwitch.isChecked).apply()
            

            // Save language setting
            val selectedLang = when (languageSpinner.selectedItemPosition) {
                1 -> "zu"
                2 -> "af"
                else -> "en"
            }
            saveLanguage(selectedLang)

            // Recreate activity so language applies instantly
            recreate()

            // Notification + Toast
            sendLocalNotification("Settings updated successfully!")
            Toast.makeText(this, "Settings saved!", Toast.LENGTH_SHORT).show()

            // Sound logic
            if (soundSwitch.isChecked) {
                if (!isPlaying) {
                    mediaPlayer = MediaPlayer.create(this, R.raw.brooklynbloodpop_slowed)
                    mediaPlayer?.isLooping = true
                    mediaPlayer?.start()
                    isPlaying = true
                } else {
                    mediaPlayer?.stop()
                    mediaPlayer?.release()
                    mediaPlayer = null
                    isPlaying = false
                }
            } else {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                isPlaying = false
            }
        }

        backButton.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    // ---------------------------
    // LANGUAGE SAVE + LOAD
    // ---------------------------
    private fun saveLanguage(lang: String) {
        val editor = prefs.edit()
        editor.putString("language", lang)
        editor.apply()
    }

    private fun loadLanguage() {

        val prefs = getSharedPreferences("game_settings", MODE_PRIVATE)
        val lang = prefs.getString("language", "en") ?: "en"

        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = Configuration()
        config.setLocale(locale)

        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    // ---------------------------
    // NOTIFICATION
    // ---------------------------
    @SuppressLint("MissingPermission")
    private fun sendLocalNotification(message: String) {
        val builder = NotificationCompat.Builder(this, "ninja_channel")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Ninja Game")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(this)) {
            notify(1001, builder.build())
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Ninja Notifications"
            val descriptionText = "Notifications for Ninja Game updates"
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel("ninja_channel", name, importance)
            channel.description = descriptionText

            val notificationManager: NotificationManager =
                getSystemService(NotificationManager::class.java)

            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
