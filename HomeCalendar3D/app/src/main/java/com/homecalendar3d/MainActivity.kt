package com.homecalendar3d

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 40, 24, 24)
            setBackgroundColor(0xFF050B0B.toInt())
        }
        fun label(text: String, size: Float = 18f) {
            root.addView(TextView(this).apply {
                this.text = text; textSize = size; setTextColor(0xFFFFFFFF.toInt())
                setPadding(0, 12, 0, 12)
            })
        }
        fun button(text: String, action: () -> Unit) {
            root.addView(Button(this).apply { this.text = text; setOnClickListener { action() } })
        }
        label("HOME CALENDAR 3D", 26f)
        label("पंचांग स्थान: वाराणसी, उत्तर प्रदेश")
        label("अपने होम स्क्रीन पर खाली जगह दबाकर Widgets खोलें और नीचे दिए गए Home Calendar 3D widgets जोड़ें।")
        button("डिजाइन और टेक्स्ट सेटिंग") { startActivity(Intent(this, SettingsActivity::class.java)) }
        button("आज के विजेट अपडेट करें") { CalendarWidgetProvider.refreshAll(this) }
        label("उपलब्ध विजेट:", 20f)
        label("1. Current Festival\n2. Upcoming Events\n3. Date & Time\n4. Month & Year\n5. Weekly Calendar")
        label("नोट: तिथि के लिए अभी प्रमाणित पंचांग डेटा स्रोत जोड़ा जाना बाकी है।")
        setContentView(root)
    }
}
