package com.sultan.warpathbot

import android.accessibilityservice.AccessibilityService
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.HardwareBuffer
import android.os.Build
import android.view.Display
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class WarpathAccessibilityService : AccessibilityService() {
    private var windowManager: WindowManager? = null
    private var panel: LinearLayout? = null
    private var running = false
    private var status: TextView? = null
    private val textRecognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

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
            maxWidth = 620
        }
        box.addView(status)
        box.addView(Button(this).apply {
            text = "تشغيل"
            setOnClickListener {
                running = true
                status?.text = "الحالة: نشط — التعرف على الشاشة متاح، والتنفيذ الآلي لم يُفعّل بعد."
            }
        })
        box.addView(Button(this).apply {
            text = "فحص الشاشة والتعرف على النص"
            setOnClickListener { scanCurrentScreen() }
        })
        box.addView(Button(this).apply {
            text = "إيقاف مؤقت"
            setOnClickListener { pauseAutomation("متوقف مؤقتاً") }
        })
        box.addView(Button(this).apply {
            text = "إغلاق اللوحة"
            setOnClickListener { removeOverlay() }
        })
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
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

    private fun scanCurrentScreen() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            status?.text = "فحص الشاشة يحتاج Android 11 أو أحدث."
            return
        }
        if (running.not()) {
            status?.text = "اضغط تشغيل أولاً ثم أعد فحص الشاشة."
            return
        }
        status?.text = "جارٍ فحص الشاشة..."
        captureAndRecognize()
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun captureAndRecognize() {
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(screenshot: ScreenshotResult) {
                val buffer: HardwareBuffer = screenshot.hardwareBuffer
                val hardwareBitmap = Bitmap.wrapHardwareBuffer(buffer, screenshot.colorSpace)
                buffer.close()
                if (hardwareBitmap == null) {
                    status?.text = "تعذر تجهيز صورة الشاشة."
                    return
                }
                val bitmap = hardwareBitmap.copy(Bitmap.Config.ARGB_8888, false)
                hardwareBitmap.recycle()
                if (bitmap == null) {
                    status?.text = "تعذر تحويل صورة الشاشة."
                    return
                }
                val image = InputImage.fromBitmap(bitmap, 0)
                textRecognizer.process(image)
                    .addOnSuccessListener { result ->
                        val recognized = result.textBlocks.take(8).joinToString("\n") { block ->
                            val bounds = block.boundingBox
                            if (bounds == null) block.text else "${block.text} [مركز: ${bounds.centerX()}, ${bounds.centerY()}]"
                        }.take(600)
                        status?.text = if (recognized.isBlank()) {
                            "لم يتم العثور على نص واضح في الشاشة."
                        } else {
                            "النص المكتشف:\n$recognized"
                        }
                        bitmap.recycle()
                    }
                    .addOnFailureListener {
                        status?.text = "تعذر التعرف على النص. أعد المحاولة."
                        bitmap.recycle()
                    }
            }

            override fun onFailure(errorCode: Int) {
                status?.text = "فشل التقاط الشاشة (رمز $errorCode)."
            }
        })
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
        textRecognizer.close()
        super.onDestroy()
    }

    companion object {
        private const val WARPATH_PACKAGE = "com.wondergames.warpath.gp"
    }
}
