package student.projects.ninjagame

import android.content.Context
import android.media.MediaPlayer

object MusicManager {
    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false

    fun startMusic(context: Context) {
        if (isPlaying) return

        mediaPlayer = MediaPlayer.create(context.applicationContext, R.raw.brooklynbloodpop_slowed)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()
        isPlaying = true
    }

    fun stopMusic() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        isPlaying = false
    }

    fun pauseMusic() {
        mediaPlayer?.pause()
        isPlaying = false
    }

    fun resumeMusic() {
        mediaPlayer?.start()
        isPlaying = true
    }
}
