package com.example.procrosshair

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button

class CrosshairService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var crosshairView: CrosshairView
    private lateinit var grenadeBtn: Button
    private var timer: CountDownTimer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startNotification()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            WindowManager.LayoutParams.TYPE_PHONE

        // 1. طبقة مؤشر التصويب في المنتصف (لا تعيق اللمس إطلاقاً)
        crosshairView = CrosshairView(this)
        val crossParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        windowManager.addView(crosshairView, crossParams)

        // 2. زر مؤقت القنابل اليدوية (5 ثوانٍ) في أعلى يمين الشاشة
        grenadeBtn = Button(this).apply {
            text = "💣 5s"
            textSize = 13f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.argb(160, 40, 40, 40))
            setOnClickListener { startGrenadeCountdown() }
        }
        val btnParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 24
            y = 140
        }
        windowManager.addView(grenadeBtn, btnParams)
    }

    private fun startGrenadeCountdown() {
        timer?.cancel()
        timer = object : CountDownTimer(5000, 100) {
            override fun onTick(millisUntilFinished: Long) {
                val sec = String.format("%.1f", millisUntilFinished / 1000.0)
                grenadeBtn.text = "🔥 $sec"
                grenadeBtn.setBackgroundColor(
                    if (millisUntilFinished < 1500) Color.argb(210, 220, 30, 30)
                    else Color.argb(180, 230, 130, 0)
                )
            }
            override fun onFinish() {
                grenadeBtn.text = "💥 ارمِ!"
                grenadeBtn.postDelayed({
                    grenadeBtn.text = "💣 5s"
                    grenadeBtn.setBackgroundColor(Color.argb(160, 40, 40, 40))
                }, 1000)
            }
        }.start()
    }

    private fun startNotification() {
        val channelId = "crosshair_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Crosshair", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("مؤشر القنص نشط")
            .setContentText("المؤشر ومؤقت القنابل يعملان")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .build()
        startForeground(2, notification)
    }

    override fun onDestroy() {
        timer?.cancel()
        windowManager.removeView(crosshairView)
        windowManager.removeView(grenadeBtn)
        super.onDestroy()
    }

    inner class CrosshairView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 4f
            style = Paint.Style.STROKE
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val prefs = context.getSharedPreferences("CrosshairPrefs", Context.MODE_PRIVATE)
            val style = prefs.getInt("style", 2)
            val cx = width / 2f
            val cy = height / 2f

            when (style) {
                1 -> { // نقطة حمراء
                    paint.style = Paint.Style.FILL
                    paint.color = Color.RED
                    canvas.drawCircle(cx, cy, 6f, paint)
                }
                2 -> { // علامة + خضراء
                    paint.style = Paint.Style.STROKE
                    paint.color = Color.GREEN
                    canvas.drawLine(cx - 18f, cy, cx - 5f, cy, paint)
                    canvas.drawLine(cx + 5f, cy, cx + 18f, cy, paint)
                    canvas.drawLine(cx, cy - 18f, cx, cy - 5f, paint)
                    canvas.drawLine(cx, cy + 5f, cx, cy + 18f, paint)
                }
                3 -> { // دائرة قنص سماوية مع نقطة
                    paint.style = Paint.Style.STROKE
                    paint.color = Color.CYAN
                    canvas.drawCircle(cx, cy, 22f, paint)
                    paint.style = Paint.Style.FILL
                    canvas.drawCircle(cx, cy, 3f, paint)
                }
            }
        }
    }
}
