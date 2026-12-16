package com.homecalendar3d

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.*

class SettingsActivity : Activity() {
    private val colors = intArrayOf(0xFFFFE27A.toInt(), Color.WHITE, 0xFF80DEEA.toInt(), 0xFFFFAB91.toInt())
    private var colorIndex = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("design", MODE_PRIVATE)
        colorIndex = colors.indexOf(prefs.getInt("textColor", colors[0])).coerceAtLeast(0)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(24, 30, 24, 30)
            setBackgroundColor(0xFF050B0B.toInt())
        }
        fun text(s: String) { root.addView(TextView(this).apply {
            text = s; textSize = 17f; setTextColor(Color.WHITE); setPadding(0, 12, 0, 8)
        }) }
        text("HOME CALENDAR 3D • DESIGN SETTINGS")
        text("Main text size")
        val seek = SeekBar(this).apply { max = 28; progress = prefs.getInt("textSize", 18) - 12 }
        root.addView(seek)
        val sizeLabel = TextView(this).apply { setTextColor(Color.WHITE) }
        root.addView(sizeLabel)
        fun saveSize(v: Int) { prefs.edit().putInt("textSize", v + 12).apply(); sizeLabel.text = "${v+12} sp" }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, from: Boolean) { saveSize(p) }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        saveSize(seek.progress)
        text("Text color")
        root.addView(Button(this).apply {
            this.text = "अगला टेक्स्ट कलर"
            setOnClickListener {
                colorIndex = (colorIndex + 1) % colors.size
                prefs.edit().putInt("textColor", colors[colorIndex]).apply()
                Toast.makeText(this@SettingsActivity, "रंग सेव हुआ", Toast.LENGTH_SHORT).show()
            }
        })
        text("Background color")
        root.addView(Button(this).apply {
            this.text = "Emerald / Navy बदलें"
            setOnClickListener {
                val old = prefs.getInt("backgroundColor", 0xFF075044.toInt())
                val next = if (old == 0xFF075044.toInt()) 0xFF10243D.toInt() else 0xFF075044.toInt()
                prefs.edit().putInt("backgroundColor", next).apply()
            }
        })
        text("Font style")
        val spinner = Spinner(this)
        val fonts = listOf("Default", "Sans Serif", "Serif", "Monospace")
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, fonts)
        root.addView(spinner)
        spinner.setSelection(prefs.getInt("fontStyle", 0).coerceIn(0, 2))
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                prefs.edit().putInt("fontStyle", position.coerceAtMost(2)).apply()
            }
        }
        root.addView(Button(this).apply {
            text = "Save & Update Widgets"
            setOnClickListener { CalendarWidgetProvider.refreshAll(this@SettingsActivity); finish() }
        })
        text("Widget का आकार Home Screen पर long-press करके launcher से बदलें।")
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
