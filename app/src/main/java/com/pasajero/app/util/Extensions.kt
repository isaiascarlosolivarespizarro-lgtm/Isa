package com.pasajero.app.util

import android.view.View
import java.util.Locale

fun View.visible() { visibility = View.VISIBLE }
fun View.gone() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

/** Animated show with fade + slight upward translation. */
fun View.fadeIn(duration: Long = 300) {
    if (visibility == View.VISIBLE && alpha == 1f) return
    alpha = 0f
    translationY = 24f
    visible()
    animate().alpha(1f).translationY(0f).setDuration(duration).start()
}

fun View.fadeOut(duration: Long = 200, onEnd: () -> Unit = {}) {
    animate().alpha(0f).setDuration(duration).withEndAction {
        gone()
        onEnd()
    }.start()
}

fun Double.formatKm(): String = String.format(Locale.getDefault(), "%.1f", this)

fun Int.clpFormat(): String = "$" + String.format(Locale.US, "%,d", this).replace(",", ".")
