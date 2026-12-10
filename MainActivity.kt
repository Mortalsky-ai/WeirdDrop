package in.weirddrop.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (24 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(0xFFF7F4ED.toInt())
        }
        val title = TextView(this).apply {
            text = "WeirdDrop"
            textSize = 30f
            setTextColor(0xFF222222.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Small drops of knowledge for your UPSC preparation."
            textSize = 16f
            setTextColor(0xFF555555.toInt())
            gravity = Gravity.CENTER
            setPadding(0, pad / 2, 0, pad)
        }
        val instructions = TextView(this).apply {
            text = "Add the WeirdDrop widget from your phone's Home Screen widget picker. Tap the ↻ button on the widget for another syllabus-linked fact."
            textSize = 15f
            setTextColor(0xFF333333.toInt())
            gravity = Gravity.CENTER
        }
        val refresh = Button(this).apply {
            text = "Show another fact"
            setOnClickListener { FactWidgetProvider.refreshAll(this@MainActivity) }
        }
        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(instructions)
        layout.addView(refresh)
        setContentView(layout)
    }
}
