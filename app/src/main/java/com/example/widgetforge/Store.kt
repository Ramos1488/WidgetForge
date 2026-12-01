package com.example.widgetforge

import android.content.Context
import android.graphics.Color

data class Cfg(
    var text: String = "{time}\n{date}\nBattery {battery}%",
    var textColor: Int = Color.WHITE,
    var bgColor: Int = 0xCC1E1E2E.toInt(),
    var size: Int = 30,
    var radius: Int = 24
)

object Store {
    private fun p(c: Context) = c.getSharedPreferences("widgets", Context.MODE_PRIVATE)

    fun load(c: Context, id: Int): Cfg {
        val d = Cfg(); val s = p(c)
        return Cfg(
            s.getString("t$id", d.text)!!,
            s.getInt("tc$id", d.textColor),
            s.getInt("bg$id", d.bgColor),
            s.getInt("sz$id", d.size),
            s.getInt("r$id", d.radius)
        )
    }

    fun save(c: Context, id: Int, f: Cfg) {
        p(c).edit().putString("t$id", f.text).putInt("tc$id", f.textColor)
            .putInt("bg$id", f.bgColor).putInt("sz$id", f.size).putInt("r$id", f.radius).apply()
    }

    fun delete(c: Context, id: Int) {
        p(c).edit().remove("t$id").remove("tc$id").remove("bg$id").remove("sz$id").remove("r$id").apply()
    }
}
