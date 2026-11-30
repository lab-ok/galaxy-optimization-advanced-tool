package com.labok.goat.data.lab

import android.content.Context
import android.graphics.PixelFormat
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager

/**
 * Punch-hole band color (lab experiment, user mail 11-28): with Samsung "hide camera cutout" the top band is drawn black.
 * This lays a non-touchable ordinary overlay over the band (height = status bar inset, includes the cutout) in the chosen color.
 * Lives while the GOAT process is alive; GoatService keeps it alive in the background.
 */
object PunchBand {
    /** 0 = off, otherwise ARGB. */
    val COLORS = listOf(0, 0xFFFFFFFF.toInt(), 0xFFF4ECD8.toInt(), 0xFF808080.toInt())

    private var view: View? = null

    fun color(context: Context): Int = prefs(context).getInt("color", 0)

    /** Saves and applies. Returns false when overlay permission is missing. */
    fun set(context: Context, argb: Int): Boolean {
        prefs(context).edit().putInt("color", argb).apply()
        return apply(context)
    }

    fun apply(context: Context): Boolean {
        val app = context.applicationContext
        val wm = app.getSystemService(WindowManager::class.java)
        view?.let { runCatching { wm.removeView(it) } }
        view = null
        val argb = color(app)
        if (argb == 0) return true
        if (!Settings.canDrawOverlays(app)) return false
        val id = app.resources.getIdentifier("status_bar_height", "dimen", "android")
        val height = if (id != 0) app.resources.getDimensionPixelSize(id) else (24 * app.resources.displayMetrics.density).toInt()
        val band = View(app).apply {
            setBackgroundColor(argb)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            setFitInsetsTypes(0)
            title = "GOAT punch band"
        }
        return runCatching { wm.addView(band, params); view = band }.isSuccess
    }

    private fun prefs(context: Context) = context.getSharedPreferences("lab_punch_band", Context.MODE_PRIVATE)
}
