package com.labok.goat.data.display

import android.content.Context
import android.os.Build

/**
 * Galaxy Z Flip cover screen (issue #1, Flip6 diagnostic 11-30): the cover screen is its own display (id 1, 720x748 on
 * Flip6) whose density can be forced separately, like `wm density 300 -d 1`. GOAT's fold logic only manages display 0,
 * so this is a separate, manual setting shown on Flips only.
 */
object CoverScreen {
    /** Flip series model numbers are SM-F7xx (Fold is SM-F9xx). */
    fun isFlip(): Boolean = Build.MANUFACTURER.equals("samsung", true) && Build.MODEL.uppercase().startsWith("SM-F7")

    /** The cover display's state, or null when this is not a Flip or no second display is found. */
    fun find(context: Context): DisplayDensity? {
        if (!isFlip()) return null
        return DpiManager(context).displays().firstOrNull { it.id != 0 && it.physical > 0 }
    }

    /** Slider range around the panel default: smaller numbers fit more on the screen. */
    fun range(physical: Int): IntRange = (physical * 6 / 10 / 10 * 10)..(physical * 13 / 10 / 10 * 10)
}
