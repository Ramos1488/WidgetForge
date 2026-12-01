package com.example.widgetforge

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.*

class EditorActivity : Activity() {
    private var id = AppWidgetManager.INVALID_APPWIDGET_ID
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        id = intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) showList() else showEditor()
    }

    private fun showList() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        val ids = AppWidgetManager.getInstance(this)
            .getAppWidgetIds(ComponentName(this, WidgetProvider::class.java))
        root.addView(TextView(this).apply {
            text = if (ids.isEmpty())
                "Добавьте виджет «Custom widget» на рабочий стол (долгое нажатие → Виджеты)."
            else "Ваши виджеты (или просто нажмите на виджет на рабочем столе):"
            textSize = 16f
        })
        ids.forEach { wid ->
            root.addView(Button(this).apply {
                text = "Виджет #$wid"
                setOnClickListener {
                    startActivity(Intent(this@EditorActivity, EditorActivity::class.java)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid))
                }
            })
        }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun parse(s: String, def: Int) = try { Color.parseColor(s.trim()) } catch (e: Exception) { def }
    private fun hex(c: Int) = String.format("#%08X", c)

    private fun EditText.onChange(f: () -> Unit) = addTextChangedListener(object : TextWatcher {
        override fun afterTextChanged(s: Editable?) = f()
        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
    })

    private fun showEditor() {
        val cfg = Store.load(this, id)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        val preview = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(160))
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        fun refresh() = preview.setImageBitmap(Renderer.render(this, cfg, dp(300), dp(150)))

        fun label(t: String) = TextView(this).apply { text = t; setPadding(0, dp(12), 0, 0) }

        val text = EditText(this).apply {
            setText(cfg.text)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 3
            onChange { cfg.text = this.text.toString(); refresh() }
        }
        val tc = EditText(this).apply {
            setText(hex(cfg.textColor)); hint = "#RRGGBB или #AARRGGBB"
            onChange { cfg.textColor = parse(this.text.toString(), cfg.textColor); refresh() }
        }
        val bg = EditText(this).apply {
            setText(hex(cfg.bgColor)); hint = "#RRGGBB или #AARRGGBB"
            onChange { cfg.bgColor = parse(this.text.toString(), cfg.bgColor); refresh() }
        }
        fun seek(max: Int, init: Int, f: (Int) -> Unit) = SeekBar(this).apply {
            this.max = max; progress = init
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) { f(p); refresh() }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        val save = Button(this).apply {
            this.text = "Сохранить"
            setOnClickListener {
                Store.save(this@EditorActivity, id, cfg)
                WidgetProvider.push(this@EditorActivity, AppWidgetManager.getInstance(this@EditorActivity), id)
                setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
                finish()
            }
        }

        root.addView(preview)
        root.addView(label("Текст (токены: {time} {date} {day} {battery})")); root.addView(text)
        root.addView(label("Цвет текста")); root.addView(tc)
        root.addView(label("Цвет фона")); root.addView(bg)
        root.addView(label("Размер текста")); root.addView(seek(80, cfg.size) { cfg.size = it.coerceAtLeast(8) })
        root.addView(label("Скругление")); root.addView(seek(60, cfg.radius) { cfg.radius = it })
        root.addView(save, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        setContentView(ScrollView(this).apply { addView(root) })
        refresh()
    }
}
