package student.projects.ninjagame

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

fun Context.loadLanguage() {
    val prefs = getSharedPreferences("game_settings", Context.MODE_PRIVATE)
    val lang = prefs.getString("app_language", "en") ?: "en"

    val locale = Locale(lang)
    Locale.setDefault(locale)

    val config = Configuration()
    config.setLocale(locale)
    resources.updateConfiguration(config, resources.displayMetrics)
}
