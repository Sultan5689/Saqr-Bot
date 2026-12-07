package com.sultan.warpathbot

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(0xFF101820.toInt())
        }
        val title = TextView(this).apply {
            text = "متحكم Warpath"
            textSize = 26f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "الإعداد الأولي: فعّل صلاحية إمكانية الوصول ثم افتح اللعبة."
            textSize = 16f
            setTextColor(0xFFE2E8F0.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        root.addView(title, match())
        root.addView(status, match())
        root.addView(actionButton("1. تفعيل خدمة التحكم") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(actionButton("2. السماح بالظهور فوق التطبيقات") {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else {
                status.text = "صلاحية الظهور العائم مفعّلة."
            }
        })
        root.addView(actionButton("3. فتح Warpath") {
            val launch = packageManager.getLaunchIntentForPackage("com.lilithgame.wgame.gp")
            if (launch != null) startActivity(launch)
            else status.text = "لم يتم العثور على اللعبة بهذا المعرّف. سنضيف اختيار التطبيق في مرحلة التهيئة."
        })
        root.addView(actionButton("حول الأتمتة والجدولة") {
            status.text = "الجدولة ومحرك المهام قيد البناء. لن يتم تنفيذ نقرات عشوائية قبل معايرة عناصر اللعبة واختبارها."
        })
        setContentView(root)
    }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 12 }
        }

    private fun match() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )
}
