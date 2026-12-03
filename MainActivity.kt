package com.example.procrosshair

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val REQ_OVERLAY = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("CrosshairPrefs", Context.MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "مؤشر القنص ومؤقت القنابل"
            textSize = 23f
            setTextColor(Color.GREEN)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }

        val desc = TextView(this).apply {
            text = "• مؤشر تصويب دقيق في منتصف الشاشة\n• زر مؤقت 5 ثوانٍ للقنابل اليدوية على طرف الشاشة"
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }

        val styleGroup = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }
        val rbDot = RadioButton(this).apply { text = "نقطة حمراء"; id = 1 }
        val rbPlus = RadioButton(this).apply { text = "علامة + خضراء"; id = 2 }
        val rbCircle = RadioButton(this).apply { text = "دائرة قنص سماوية"; id = 3 }
        styleGroup.addView(rbDot)
        styleGroup.addView(rbPlus)
        styleGroup.addView(rbCircle)
        styleGroup.check(prefs.getInt("style", 2))

        styleGroup.setOnCheckedChangeListener { _, checkedId ->
            prefs.edit().putInt("style", checkedId).apply()
        }

        val btnStart = Button(this).apply {
            text = "تشغيل مؤشر القنص والمؤقت"
            textSize = 17f
            setOnClickListener { startOverlay() }
        }

        val btnStop = Button(this).apply {
            text = "إيقاف المؤشر"
            setOnClickListener {
                stopService(Intent(this@MainActivity, CrosshairService::class.java))
                Toast.makeText(this@MainActivity, "تم إيقاف المؤشر", Toast.LENGTH_SHORT).show()
            }
        }

        layout.addView(title)
        layout.addView(desc)
        layout.addView(styleGroup)
        layout.addView(btnStart)
        layout.addView(btnStop)
        setContentView(layout)
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivityForResult(intent, REQ_OVERLAY)
            return
        }
        val intent = Intent(this, CrosshairService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        Toast.makeText(this, "تم تفعيل مؤشر القنص والمؤقت!", Toast.LENGTH_SHORT).show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_OVERLAY && Settings.canDrawOverlays(this)) {
            startOverlay()
        }
    }
}
