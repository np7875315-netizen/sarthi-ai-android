package com.sarthi.ai.services

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.LinearLayout
import android.widget.TextView
import com.sarthi.ai.MainActivity

class FloatingAssistantService : Service() {
    private var bubble: View? = null
    private var card: View? = null
    private var wm: WindowManager? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        showBubble()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showCard()
        return START_NOT_STICKY
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE

    private fun showBubble() {
        val d = resources.displayMetrics.density
        val size = (56 * d).toInt()
        val tv = TextView(this).apply {
            text = "S"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#6927E8"))
            }
            setOnClickListener {
                startActivity(Intent(this@FloatingAssistantService, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP))
            }
        }
        bubble = tv
        val params = WindowManager.LayoutParams(
            size, size, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (24 * d).toInt()
            y = (180 * d).toInt()
        }
        try { wm?.addView(tv, params) } catch (_: Exception) {}
    }

    private fun showCard() {
        if (card != null) return
        val d = resources.displayMetrics.density
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((16 * d).toInt(), (14 * d).toInt(), (16 * d).toInt(), (14 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 20 * d
                setColor(Color.parseColor("#F2F1FF"))
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins((16 * d).toInt(), 0, (16 * d).toInt(), 0)
            }
        }
        val title = TextView(this).apply {
            text = "SARTHI"
            setTextColor(Color.parseColor("#6927E8"))
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        val body = TextView(this).apply {
            text = "Listening… say your command."
            setTextColor(Color.parseColor("#171A63"))
            textSize = 13f
            setPadding(0, (8 * d).toInt(), 0, 0)
        }
        val dismiss = TextView(this).apply {
            text = "Dismiss"
            setTextColor(Color.parseColor("#B44A5E"))
            textSize = 12f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.END
            setPadding(0, (10 * d).toInt(), 0, 0)
            setOnClickListener { hideCard() }
        }
        root.addView(title)
        root.addView(body)
        root.addView(dismiss)
        card = root
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = (100 * d).toInt()
        }
        try { wm?.addView(root, params) } catch (_: Exception) {}
    }

    private fun hideCard() {
        card?.let { try { wm?.removeView(it) } catch (_: Exception) {} }
        card = null
    }

    override fun onDestroy() {
        hideCard()
        bubble?.let { try { wm?.removeView(it) } catch (_: Exception) {} }
        super.onDestroy()
    }
}
