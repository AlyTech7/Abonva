package com.abonva.app.ui

import android.app.Activity
import android.os.Build
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.abonva.app.R

/**
 * Safe area / edge-to-edge para cualquier dispositivo:
 * status bar, navigation bar (gesto o 3 botones), notches y cutouts.
 *
 * El fondo puede dibujarse bajo las barras del sistema; el contenido
 * se separa con padding basado en insets reales (no valores fijos).
 */
object AbonvaSafeArea {

    private data class BasePad(val left: Int, val top: Int, val right: Int, val bottom: Int)

    /** Activa edge-to-edge. [lightContent] = iconos claros (cabeceras oscuras / auth). */
    fun install(activity: ComponentActivity, lightContent: Boolean = true) {
        val scrim = 0x00000000
        if (lightContent) {
            activity.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(scrim),
                navigationBarStyle = SystemBarStyle.dark(scrim),
            )
        } else {
            activity.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(scrim, scrim),
                navigationBarStyle = SystemBarStyle.light(scrim, scrim),
            )
        }
        // API 28+: contenido puede entrar en el cutout; nosotros lo compensamos con insets.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            activity.window.attributes = activity.window.attributes.apply {
                layoutInDisplayCutoutMode =
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    fun safeInsets(insets: WindowInsetsCompat): Insets =
        insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
        )

    /**
     * Aplica padding top += status/cutout sin acumular en re-layouts.
     * Ideal para cabeceras oscuras edge-to-edge.
     */
    fun protectTop(view: View, extraTopDp: Float = 0f) {
        ensureBase(view)
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, windowInsets ->
            val safe = safeInsets(windowInsets)
            val base = baseOf(v)
            val extra = dp(v, extraTopDp)
            v.updatePadding(
                left = base.left,
                top = base.top + safe.top + extra,
                right = base.right,
                bottom = base.bottom,
            )
            windowInsets
        }
        view.requestApplyInsets()
    }

    /** Padding bottom += nav/gesto. */
    fun protectBottom(view: View, extraBottomDp: Float = 0f) {
        ensureBase(view)
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, windowInsets ->
            val safe = safeInsets(windowInsets)
            val base = baseOf(v)
            val extra = dp(v, extraBottomDp)
            v.updatePadding(
                left = base.left,
                top = base.top,
                right = base.right,
                bottom = base.bottom + safe.bottom + extra,
            )
            windowInsets
        }
        view.requestApplyInsets()
    }

    /** Top + bottom + lados (cutout landscape / fold). */
    fun protectAll(
        view: View,
        top: Boolean = true,
        bottom: Boolean = true,
        sides: Boolean = true,
        extraTopDp: Float = 0f,
        extraBottomDp: Float = 0f,
    ) {
        ensureBase(view)
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, windowInsets ->
            val safe = safeInsets(windowInsets)
            val base = baseOf(v)
            v.updatePadding(
                left = base.left + if (sides) safe.left else 0,
                top = base.top + if (top) safe.top + dp(v, extraTopDp) else 0,
                right = base.right + if (sides) safe.right else 0,
                bottom = base.bottom + if (bottom) safe.bottom + dp(v, extraBottomDp) else 0,
            )
            windowInsets
        }
        view.requestApplyInsets()
    }

    /**
     * Main shell: cabeceras gestionan el top; la nav flotante + zona de gesto el bottom.
     * Lados en el contenedor de fragmentos para foldables / landscape.
     */
    fun protectMainShell(
        activity: Activity,
        root: View,
        fragmentHost: View,
        bottomBar: View,
        extraBottomDp: Float = 8f,
    ) {
        ensureBase(fragmentHost)
        ensureBase(bottomBar)
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, windowInsets ->
            val safe = safeInsets(windowInsets)
            val hostBase = baseOf(fragmentHost)
            fragmentHost.updatePadding(
                left = hostBase.left + safe.left,
                top = hostBase.top,
                right = hostBase.right + safe.right,
                bottom = hostBase.bottom,
            )
            val barBase = baseOf(bottomBar)
            bottomBar.updatePadding(
                left = barBase.left + safe.left,
                top = barBase.top,
                right = barBase.right + safe.right,
                bottom = barBase.bottom + safe.bottom + dp(bottomBar, extraBottomDp),
            )
            windowInsets
        }
        root.requestApplyInsets()
        // Reaplicar cuando cambie la configuración (teclado, gesto, rotación).
        ViewCompat.requestApplyInsets(root)
    }

    private fun ensureBase(view: View) {
        if (view.getTag(R.id.abonva_tag_base_padding) != null) return
        view.setTag(
            R.id.abonva_tag_base_padding,
            BasePad(view.paddingLeft, view.paddingTop, view.paddingRight, view.paddingBottom),
        )
    }

    private fun baseOf(view: View): BasePad =
        (view.getTag(R.id.abonva_tag_base_padding) as? BasePad)
            ?: BasePad(view.paddingLeft, view.paddingTop, view.paddingRight, view.paddingBottom)

    private fun dp(view: View, value: Float): Int =
        if (value == 0f) 0 else (value * view.resources.displayMetrics.density + 0.5f).toInt()

    /** Propaga request de insets a hijos (útil tras replace de fragment). */
    fun request(view: View?) {
        view ?: return
        ViewCompat.requestApplyInsets(view)
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                ViewCompat.requestApplyInsets(view.getChildAt(i))
            }
        }
    }
}
