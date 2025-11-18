package student.projects.ninjagame

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect

class Ninja(context: Context) {

    private val bitmap: Bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.ninja)
    private val scaledBitmap: Bitmap

    var x = 100f
    var y = 0f
    val ninjaWidth = 150
    val ninjaHeight = 150

    private var velocityY = 0f
    private val gravity = 2f
    private val jumpForce = -33f  // higher jump
    private var jumpCount = 0
    private val maxJumps = 2       // allow double jump

    init {
        scaledBitmap = Bitmap.createScaledBitmap(bitmap, ninjaWidth, ninjaHeight, false)
    }

    fun update(floorY: Float) {
        y += velocityY
        velocityY += gravity

        // Reset jumps when on the floor
        if (y > floorY - ninjaHeight) {
            y = floorY - ninjaHeight
            velocityY = 0f
            jumpCount = 0
        }
    }

    fun jump() {
        if (jumpCount < maxJumps) {
            velocityY = jumpForce
            jumpCount++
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
            (x + ninjaWidth - padding).toInt(),
            (y + ninjaHeight - padding).toInt()
        )
    }

    // Correctly placed function to reset jumps
    fun resetJumps() {
        jumpCount = 0
        velocityY = 0f
    }
}
