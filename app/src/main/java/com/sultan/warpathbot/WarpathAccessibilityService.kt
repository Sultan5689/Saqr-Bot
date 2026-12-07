package com.sultan.warpathbot

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class WarpathAccessibilityService : AccessibilityService() {
    private var windowManager: WindowManager? = null
    private var panel: LinearLayout? = null
    private var running = false
    private var status: TextView? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val foregroundPackage = event?.packageName?.toString() ?: return
        if (foregroundPackage == WARPATH_PACKAGE) {
            showOverlay()
        } else if (panel != null) {
            removeOverlay()
        }
    }

    override fun onInterrupt() {
        pauseAutomation("تمت مقاطعة الخدمة")
    }

    private fun showOverlay() {
        if (!android.provider.Settings.canDrawOverlays(this) || panel != null) return
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 10, 14, 10)
            setBackgroundColor(0xEE18212B.toInt())
        }
        status = TextView(this).apply {
            text = "Warpath Bot: متوقف"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 13f
        }
        box.addView(status)
        box.addView(Button(this).apply {
            text = "تشغيل"
            setOnClickListener {
                running = true
                status?.text = "الحالة: جاهز — بانتظار إعداد المهام"
            }
        })
        box.addView(Button(this).apply {
            text = "إيقاف مؤقت"
            setOnClickListener { pauseAutomation("متوقف مؤقتاً") }
        })
        box.addView(Button(this).apply {
            text = "إغلاق اللوحة"
            setOnClickListener { removeOverlay() }
        })
        // minSdk is 26, so TYPE_APPLICATION_OVERLAY is always available.
        val type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 16
            y = 180
        }
        try {
            windowManager?.addView(box, params)
            panel = box
        } catch (_: Exception) {
            status?.text = "تعذر عرض اللوحة. تحقق من صلاحية الظهور فوق التطبيقات."
        }
    }

    private fun pauseAutomation(message: String) {
        running = false
        status?.text = "Warpath Bot: $message"
    }

    private fun removeOverlay() {
        pauseAutomation("متوقف")
        try { panel?.let { windowManager?.removeView(it) } } catch (_: Exception) {}
        panel = null
    }

    override fun onDestroy() {
        removeOverlay()
        super.onDestroy()
    }

    companion object {
        private const val WARPATH_PACKAGE = "com.wondergames.warpath.gp"
    }
}
