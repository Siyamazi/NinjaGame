package student.projects.ninjagame

import android.graphics.Rect

object RectUtils {
    fun intersects(r1: Rect, r2: Rect): Boolean {
        return Rect.intersects(r1, r2)
    }
}
