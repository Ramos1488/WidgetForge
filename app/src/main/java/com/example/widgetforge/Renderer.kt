package com.example.widgetforge

import android.content.Context
import android.graphics.*
import android.os.BatteryManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.text.SimpleDateFormat
import java.util.*

object Renderer {
    // Токены: {time} {date} {day} {battery}
    fun expand(c: Context, s: String): String {
        val now = Date(); val l = Locale.getDefault()
        val bat = (c.getSystemService(Context.BATTERY_SERVICE) as BatteryManager)
            .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return s.replace("{time}", SimpleDateFormat("HH:mm", l).format(now))
            .replace("{date}", SimpleDateFormat("d MMMM", l).format(now))
            .replace("{day}", SimpleDateFormat("EEEE", l).format(now))
            .replace("{battery}", bat.toString())
    }

    fun render(c: Context, cfg: Cfg, w: Int, h: Int): Bitmap {
        val d = c.resources.displayMetrics.density
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        val r = cfg.radius * d
        cv.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), r, r,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cfg.bgColor })

        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cfg.textColor; textSize = cfg.size * d
        }
        val pad = (12 * d).toInt()
        val text = expand(c, cfg.text)
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, tp, (w - 2 * pad).coerceAtLeast(10))
            .setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        cv.translate(pad.toFloat(), (h - layout.height) / 2f)
        layout.draw(cv)
        return bmp
    }
}
