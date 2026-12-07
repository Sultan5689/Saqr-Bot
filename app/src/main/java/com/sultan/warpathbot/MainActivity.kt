package com.sultan.warpathbot

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val taskNames = linkedMapOf(
        "resources" to "متابعة الموارد",
        "troops" to "متابعة القوات",
        "daily" to "المهام اليومية",
        "base" to "تطوير القاعدة"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 34, 22, 28)
            setBackgroundColor(0xFF101820.toInt())
        }
        val title = TextView(this).apply {
            text = "متحكم Warpath"
            textSize = 27f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "جاهز للإعداد. اختر أوقات التذكير وفعّل الصلاحيات."
            textSize = 15f
            setTextColor(0xFFE2E8F0.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 18)
        }

        root.addView(title, match())
        root.addView(status, match())
        root.addView(actionButton("السماح بالظهور فوق التطبيقات") {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else status.text = "صلاحية اللوحة العائمة مفعّلة."
        })
        root.addView(actionButton("تفعيل خدمة إمكانية الوصول") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(actionButton("فتح لعبة Warpath") {
            val launch = packageManager.getLaunchIntentForPackage(WARPATH_PACKAGE)
            if (launch != null) startActivity(launch)
            else status.text = "لم أجد Warpath. ثبّت النسخة الرسمية من Google Play أولاً."
        })

        val section = TextView(this).apply {
            text = "جدولة التذكيرات اليومية"
            textSize = 19f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 26, 0, 8)
        }
        root.addView(section, match())
        taskNames.forEach { (id, name) ->
            val saved = getPreferences(MODE_PRIVATE).getString("time_$id", null)
            root.addView(actionButton(if (saved == null) "تحديد وقت: $name" else "$name — $saved") {
                showTimePicker(id, name)
            })
        }
        root.addView(actionButton("إيقاف جميع التذكيرات") {
            taskNames.keys.forEach { WorkManager.getInstance(this).cancelUniqueWork(workName(it)) }
            status.text = "تم إيقاف التذكيرات المجدولة."
        })
        root.addView(actionButton("معلومات عن حالة المشروع") {
            status.text = "الجدولة ترسل تذكيراً يومياً فقط. تنفيذ حركات داخل اللعبة لن يُفعّل قبل معايرة الشاشة واختبار كل خطوة بأمان."
        })

        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun showTimePicker(id: String, name: String) {
        val saved = getPreferences(MODE_PRIVATE).getString("time_$id", null)
        val parts = saved?.split(":")
        val now = Calendar.getInstance()
        val hour = parts?.getOrNull(0)?.toIntOrNull() ?: now.get(Calendar.HOUR_OF_DAY)
        val minute = parts?.getOrNull(1)?.toIntOrNull() ?: now.get(Calendar.MINUTE)
        TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            val time = "%02d:%02d".format(selectedHour, selectedMinute)
            getPreferences(MODE_PRIVATE).edit().putString("time_$id", time).apply()
            scheduleDailyReminder(id, name, selectedHour, selectedMinute)
            status.text = "تم ضبط $name يومياً عند $time."
            recreate()
        }, hour, minute, true).show()
    }

    private fun scheduleDailyReminder(id: String, name: String, hour: Int, minute: Int) {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
        }
        val delay = (next.timeInMillis - now.timeInMillis).coerceAtLeast(TimeUnit.MINUTES.toMillis(1))
        val data = Data.Builder().putString(TaskReminderWorker.KEY_TITLE, name).build()
        val request = PeriodicWorkRequestBuilder<TaskReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            workName(id),
            ExistingPeriodicWorkPolicy.REPLACE,
            request
        )
    }

    private fun workName(id: String) = "daily-warpath-$id"

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 401)
        }
    }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 9 }
        }

    private fun match() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    companion object {
        private const val WARPATH_PACKAGE = "com.wondergames.warpath.gp"
    }
}
