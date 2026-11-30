package com.labok.goat.data.lab

import android.content.Context
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.WindowManager

/**
 * Punch-hole band color (lab experiment, user mail 11-28): with Samsung "hide camera cutout" the band on the camera side
 * is drawn black. This lays a non-touchable ordinary overlay over that band in the chosen color.
 * The band side and thickness come from the display cutout (top in portrait on the cover screen, a side edge on the
 * inner screen), and are re-read on every fold/rotation. Samsung only lets GOAT draw into the band when GOAT itself is
 * set to "Full screen" in the camera cutout app list (field report 11-30: the first version stopped at the band edge).
 */
object PunchBand {
    /** 0 = off, otherwise ARGB. */
    val COLORS = listOf(0, 0xFFFFFFFF.toInt(), 0xFFF4ECD8.toInt(), 0xFF808080.toInt())

    private var view: View? = null
    private var watching = false
    private val main = Handler(Looper.getMainLooper())

    fun color(context: Context): Int = prefs(context).getInt("color", 0)

    /** Saves and applies. Returns false when overlay permission is missing. */
    fun set(context: Context, argb: Int): Boolean {
        prefs(context).edit().putInt("color", argb).apply()
        return apply(context)
    }

    /** Which edge the band is on and how thick (px), or null without a cutout. For the lab card. */
    fun band(context: Context): Pair<Int, Int>? {
        val display = context.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY) ?: return null
        val cut = display.cutout ?: return null
        return listOf(
            Gravity.TOP to cut.safeInsetTop, Gravity.BOTTOM to cut.safeInsetBottom,
            Gravity.LEFT to cut.safeInsetLeft, Gravity.RIGHT to cut.safeInsetRight
        ).maxByOrNull { it.second }?.takeIf { it.second > 0 }
    }

    fun apply(context: Context): Boolean {
        val app = context.applicationContext
        val wm = app.getSystemService(WindowManager::class.java)
        view?.let { runCatching { wm.removeView(it) } }
        view = null
        val argb = color(app)
        if (argb == 0) return true
        if (!Settings.canDrawOverlays(app)) return false
        watch(app)
        val (edge, thick) = band(app) ?: return true
        val vertical = edge == Gravity.LEFT || edge == Gravity.RIGHT
        val band = View(app).apply {
            setBackgroundColor(argb)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        val params = WindowManager.LayoutParams(
            if (vertical) thick else WindowManager.LayoutParams.MATCH_PARENT,
            if (vertical) WindowManager.LayoutParams.MATCH_PARENT else thick,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = edge
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            setFitInsetsTypes(0)
            title = "GOAT punch band"
        }
        return runCatching { wm.addView(band, params); view = band }.isSuccess
    }

    /** Fold/unfold and rotation move the band: re-apply on display changes while a color is chosen. */
    private fun watch(app: Context) {
        if (watching) return
        watching = true
        app.getSystemService(DisplayManager::class.java).registerDisplayListener(object : DisplayManager.DisplayListener {
            override fun onDisplayChanged(displayId: Int) {
                if (displayId == Display.DEFAULT_DISPLAY && color(app) != 0) main.post { apply(app) }
            }
            override fun onDisplayAdded(displayId: Int) = Unit
            override fun onDisplayRemoved(displayId: Int) = Unit
        }, main)
    }

    private fun prefs(context: Context) = context.getSharedPreferences("lab_punch_band", Context.MODE_PRIVATE)
}
