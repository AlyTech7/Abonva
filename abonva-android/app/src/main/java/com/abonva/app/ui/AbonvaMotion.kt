package com.abonva.app.ui

import android.view.View
import android.view.animation.DecelerateInterpolator

object AbonvaMotion {
    private val ease = DecelerateInterpolator(1.6f)

    fun enter(vararg views: View, staggerMs: Long = 70L) {
        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 28f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * staggerMs)
                .setDuration(520L)
                .setInterpolator(ease)
                .start()
        }
    }

    fun pulse(view: View) {
        view.animate()
            .scaleX(1.03f)
            .scaleY(1.03f)
            .setDuration(160L)
            .withEndAction {
                view.animate().scaleX(1f).scaleY(1f).setDuration(180L).start()
            }
            .start()
    }
}
