package com.ahmedalkholy.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {
    companion object { private const val SPEECH_REQUEST_CODE = 1001 }
    private val navy = Color.rgb(3, 10, 29)
    private val panel = Color.rgb(12, 29, 57)
    private val cyan = Color.rgb(0, 210, 255)
    private val purple = Color.rgb(168, 65, 255)
    private lateinit var statusText: TextView
    private lateinit var heardText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy
        window.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL
        setContentView(buildScreen())
    }

    private fun buildScreen(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(navy)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(20))
        }

        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        header.addView(text("⚙", 26, Color.WHITE).apply {
            background = circle(panel, cyan)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setOnClickListener { toast("إعدادات Ahmed AI") }
        })
        header.addView(space(14))
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        brand.addView(text("〽 Ahmed AI", 29, Color.WHITE, true))
        brand.addView(text("مساعدك الذكي الشخصي", 16, Color.LTGRAY))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(space(14))
        header.addView(text("♧", 26, Color.WHITE).apply {
            background = circle(panel, cyan)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setOnClickListener { toast("لا توجد تنبيهات جديدة") }
        })
        content.addView(header)

        val avatar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(28), 0, dp(8))
        }
        avatar.addView(text("🤖", 86, Color.WHITE).apply {
            gravity = Gravity.CENTER
            background = circle(Color.rgb(7, 35, 75), cyan)
            setPadding(dp(28), dp(20), dp(28), dp(20))
        })
        avatar.addView(text("Ahmed AI", 34, cyan, true).apply {
            setPadding(0, dp(8), 0, 0)
        })
        statusText = text("●  جاهز للاستماع...", 17, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(5, 38, 58), cyan, 28)
            setPadding(dp(22), dp(10), dp(22), dp(10))
        }
        avatar.addView(statusText)
        content.addView(avatar)

        val micArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(20), 0, dp(10))
        }
        val mic = Button(this).apply {
            text = "🎙"
            textSize = 42f
            setTextColor(Color.WHITE)
            background = circle(Color.rgb(14, 20, 75), purple)
            minWidth = dp(130)
            minHeight = dp(130)
            setOnClickListener { startListening() }
        }
        micArea.addView(mic)
        micArea.addView(text("قل «أحمد» أو اضغط لبدء الحديث", 18, Color.WHITE, true).apply {
            setPadding(0, dp(14), 0, dp(4))
        })
        heardText = text("اضغط على الميكروفون للتحدث", 14, Color.LTGRAY)
        micArea.addView(heardText)
        content.addView(micArea)

        val first = listOf(
            Triple("📞", "المكالمات", "المكالمات"),
            Triple("💬", "الرسائل", "الرسائل"),
            Triple("🟢", "واتساب", "واتساب"),
            Triple("💜", "ماسنجر", "ماسنجر"),
            Triple("✈️", "تليجرام", "تليجرام")
        )
        val second = listOf(
            Triple("🌐", "البحث على النت", "البحث على الإنترنت"),
            Triple("📅", "المواعيد", "المواعيد"),
            Triple("⏰", "التنبيهات", "التنبيهات"),
            Triple("▦", "التطبيقات", "تشغيل التطبيقات"),
            Triple("🛠", "إعدادات المساعد", "إعدادات المساعد")
        )
        content.addView(tileRow(first))
        content.addView(tileRow(second))

        val nav = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            background = rounded(panel, Color.rgb(25, 75, 130), 24)
            setPadding(dp(6), dp(12), dp(6), dp(12))
        }
        listOf("حسابي", "السجل", "الرئيسية", "الأدوات", "الإعدادات").forEach { label ->
            nav.addView(text(if (label == "الرئيسية") "⌂\n$label" else "◦\n$label",
                14, if (label == "الرئيسية") cyan else Color.WHITE, label == "الرئيسية").apply {
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(5), dp(4), dp(5))
                setOnClickListener { toast(label) }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        content.addView(nav)
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        return root
    }

    private fun tileRow(items: List<Triple<String, String, String>>): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(7), 0, dp(7))
        }
        items.forEach { item ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = rounded(panel, Color.rgb(31, 89, 155), 18)
                setPadding(dp(3), dp(12), dp(3), dp(12))
                setOnClickListener { handleTile(item.third) }
            }
            tile.addView(text(item.first, 25, cyan, true))
            tile.addView(text(item.second, 11, Color.WHITE, true))
            row.addView(tile, LinearLayout.LayoutParams(0, dp(88), 1f).apply {
                setMargins(dp(3), 0, dp(3), 0)
            })
        }
        return row
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SPEECH_REQUEST_CODE) {
            val matches = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (resultCode == RESULT_OK && !matches.isNullOrEmpty()) {
                heardText.text = "سمعتك: ${matches[0]}"
                statusText.text = "تم استقبال كلامك"
            } else {
                statusText.text = "جاهز للاستماع..."
            }
        }
    }

    private fun handleTile(name: String) {
        when (name) {
            "البحث على الإنترنت" -> {
                val intent = Intent(Intent.ACTION_WEB_SEARCH).putExtra("query", "")
                try { startActivity(intent) } catch (_: Exception) { toast("البحث غير متاح") }
            }
            "واتساب" -> openPackage("com.whatsapp")
            "ماسنجر" -> openPackage("com.facebook.orca")
            "تليجرام" -> openPackage("org.telegram.messenger")
            else -> toast("$name: سيتم ربط الوظيفة في المرحلة التالية")
        }
    }

    private fun openPackage(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) startActivity(intent) else toast("التطبيق غير مثبت على الجهاز")
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "اتكلم، أحمد AI بيسمعك")
        }
        try {
            statusText.text = "●  جاري الاستماع..."
            startActivityForResult(intent, SPEECH_REQUEST_CODE)
        } catch (_: Exception) {
            statusText.text = "التعرف على الصوت غير متاح"
            toast("خدمة التعرف على الصوت غير متاحة على هذا الجهاز")
        }
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.CENTER
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }

    private fun space(width: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(width), 1)
    }

    private fun rounded(color: Int, stroke: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), stroke)
    }

    private fun circle(color: Int, stroke: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
        setStroke(dp(2), stroke)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
