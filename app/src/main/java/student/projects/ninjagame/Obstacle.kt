package student.projects.ninjagame

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect

class Obstacle(context: Context, startX: Float, floorY: Float) {

    val obstacleWidth = 130
    val obstacleHeight = 130 // declare BEFORE using it

    private val bitmap: Bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.obstacless)
    private val scaledBitmap: Bitmap

    var x = startX
    var y = floorY - obstacleHeight // now works
    private val speed = 10f
    var passed = false // for scoring

    init {
        scaledBitmap = Bitmap.createScaledBitmap(bitmap, obstacleWidth, obstacleHeight, false)
    }

    fun update(screenWidth: Float) {
        x -= speed
        if (x + obstacleWidth < 0) {
            x = screenWidth
            passed = false
        }
    }

    fun draw(canvas: Canvas, paint: Paint) {
        canvas.drawBitmap(scaledBitmap, x, y, paint)
    }

    fun getCollisionShape(): Rect {
        val padding = 10
        return Rect(
            (x + padding).toInt(),
            (y + padding).toInt(),
            (x + obstacleWidth - padding).toInt(),
            (y + obstacleHeight - padding).toInt()
        )
    }
}
