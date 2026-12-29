package com.demotosmartphone

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var resultBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
            setBackgroundColor(0xFFF4F6FA.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 24)
        }
        content.addView(text("Demo-to-Smartphone", 25f, 0xFF14213D.toInt(), true))
        content.addView(text("Диагностика и официальное восстановление Android-устройств", 14f, 0xFF526078.toInt()))
        content.addView(gap(18))
        content.addView(section("Проверка устройства"))
        content.addView(actionButton("Сканировать устройство") { showDeviceReport() })
        content.addView(gap(10))
        content.addView(section("Центр восстановления"))
        content.addView(actionButton("Открыть настройки Android") {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        })
        content.addView(actionButton("Открыть сведения о приложении") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })
        content.addView(gap(10))
        content.addView(section("Важно"))
        content.addView(text(
            "Приложение выполняет безопасную диагностику. Оно не меняет IMEI, не обходит Knox, MDM или Retail Mode и не прошивает системные разделы. Если IMEI отображается как нули или отсутствует сеть, требуется проверка исходных заводских данных в авторизованном сервисе.",
            14f, 0xFF374151.toInt()
        ))
        content.addView(gap(16))
        content.addView(section("Результат сканирования"))
        resultBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 14, 14, 14)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        resultBox.addView(text("Нажмите «Сканировать устройство», чтобы получить сведения.", 14f, 0xFF526078.toInt()))
        content.addView(resultBox)
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun showDeviceReport() {
        resultBox.removeAllViews()
        val report = listOf(
            "Производитель" to Build.MANUFACTURER,
            "Бренд" to Build.BRAND,
            "Модель" to Build.MODEL,
            "Устройство" to Build.DEVICE,
            "Продукт" to Build.PRODUCT,
            "Android" to Build.VERSION.RELEASE,
            "SDK" to Build.VERSION.SDK_INT.toString(),
            "Сборка" to Build.DISPLAY,
            "Fingerprint" to Build.FINGERPRINT
        )
        report.forEach { (label, value) ->
            resultBox.addView(text("$label: $value", 13f, 0xFF263247.toInt()))
            resultBox.addView(gap(5))
        }
        val markers = listOf("demo", "retail", "ldu", "live")
        val identity = listOf(Build.PRODUCT, Build.DEVICE, Build.DISPLAY, Build.FINGERPRINT)
            .joinToString(" ").lowercase()
        val found = markers.filter { identity.contains(it) }
        resultBox.addView(gap(8))
        val warning = if (found.isNotEmpty()) {
            "Возможные demo-маркеры: ${found.joinToString()}. Это предварительный признак, а не подтверждение LDU."
        } else {
            "Явные demo-маркеры не найдены. Это не исключает Retail Mode или аппаратные ограничения."
        }
        resultBox.addView(text(warning, 14f, 0xFF9A3412.toInt()))
    }

    private fun section(value: String) = text(value, 18f, 0xFF14213D.toInt(), true)

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(0, 5, 0, 5)
        }

    private fun gap(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, height)
    }

    private fun actionButton(label: String, action: () -> Unit) =
        Button(this).apply {
            text = label
            isAllCaps = false
            gravity = Gravity.CENTER
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
        }
}
