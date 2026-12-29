package com.demotosmartphone

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telephony.TelephonyManager
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var resultBox: LinearLayout
    private val phonePermissionRequest = 41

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
        content.addView(actionButton("Проверить SIM и сеть") { checkPhonePermission() })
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
            "Диагностика работает только на чтение. Приложение не получает и не меняет IMEI, не обходит Knox, MDM или Retail Mode и не прошивает системные разделы. Для просмотра статуса SIM и сети Android запросит разрешение на чтение состояния телефона.",
            14f, 0xFF374151.toInt()
        ))
        content.addView(gap(16))
        content.addView(section("Результат диагностики"))
        resultBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 14, 14, 14)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        resultBox.addView(text("Выберите проверку выше.", 14f, 0xFF526078.toInt()))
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

    private fun checkPhonePermission() {
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED) {
            showNetworkReport()
        } else {
            requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), phonePermissionRequest)
        }
    }

    @Deprecated("Deprecated in Android API; retained for compatibility")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == phonePermissionRequest) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showNetworkReport()
            } else {
                resultBox.removeAllViews()
                resultBox.addView(text("Разрешение не предоставлено. Проверка SIM и сети недоступна; остальные функции приложения работают.", 14f, 0xFF9A3412.toInt()))
            }
        }
    }

    private fun showNetworkReport() {
        resultBox.removeAllViews()
        try {
            val tm = getSystemService(TELEPHONY_SERVICE) as TelephonyManager
            val simState = when (tm.simState) {
                TelephonyManager.SIM_STATE_ABSENT -> "SIM не обнаружена"
                TelephonyManager.SIM_STATE_READY -> "SIM готова"
                TelephonyManager.SIM_STATE_PIN_REQUIRED -> "Требуется PIN"
                TelephonyManager.SIM_STATE_PUK_REQUIRED -> "Требуется PUK"
                TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "SIM заблокирована сетью"
                TelephonyManager.SIM_STATE_NOT_READY -> "SIM ещё не готова"
                TelephonyManager.SIM_STATE_PERM_DISABLED -> "SIM отключена оператором"
                TelephonyManager.SIM_STATE_CARD_IO_ERROR -> "Ошибка чтения SIM"
                TelephonyManager.SIM_STATE_CARD_RESTRICTED -> "Доступ к SIM ограничен"
                else -> "Неизвестно (код ${tm.simState})"
            }
            val phoneType = when (tm.phoneType) {
                TelephonyManager.PHONE_TYPE_GSM -> "GSM"
                TelephonyManager.PHONE_TYPE_CDMA -> "CDMA"
                TelephonyManager.PHONE_TYPE_SIP -> "SIP"
                else -> "Не определён"
            }
            val dataState = when (tm.dataState) {
                TelephonyManager.DATA_CONNECTED -> "Подключено"
                TelephonyManager.DATA_CONNECTING -> "Подключение"
                TelephonyManager.DATA_DISCONNECTED -> "Отключено"
                TelephonyManager.DATA_SUSPENDED -> "Приостановлено"
                else -> "Неизвестно"
            }
            val networkType = networkTypeName(tm.dataNetworkType)
            val report = listOf(
                "Состояние SIM" to simState,
                "Оператор SIM" to (tm.simOperatorName.ifBlank { "Не определён" }),
                "Оператор сети" to (tm.networkOperatorName.ifBlank { "Нет данных / нет регистрации" }),
                "Тип телефонии" to phoneType,
                "Мобильные данные" to dataState,
                "Тип сети передачи данных" to networkType
            )
            report.forEach { (label, value) ->
                resultBox.addView(text("$label: $value", 14f, 0xFF263247.toInt()))
                resultBox.addView(gap(6))
            }
            resultBox.addView(gap(8))
            resultBox.addView(text("Это диагностические сведения Android. Они не подтверждают исправность радиомодуля и не позволяют восстановить IMEI.", 13f, 0xFF9A3412.toInt()))
        } catch (e: SecurityException) {
            resultBox.addView(text("Android не разрешил прочитать состояние SIM/сети. Проверьте разрешение приложения.", 14f, 0xFF9A3412.toInt()))
        } catch (e: Exception) {
            resultBox.addView(text("Не удалось получить сведения: ${e.javaClass.simpleName}", 14f, 0xFF9A3412.toInt()))
        }
    }

    private fun networkTypeName(type: Int): String = when (type) {
        TelephonyManager.NETWORK_TYPE_GPRS -> "2G GPRS"
        TelephonyManager.NETWORK_TYPE_EDGE -> "2G EDGE"
        TelephonyManager.NETWORK_TYPE_UMTS -> "3G UMTS"
        TelephonyManager.NETWORK_TYPE_HSDPA -> "3G HSDPA"
        TelephonyManager.NETWORK_TYPE_HSUPA -> "3G HSUPA"
        TelephonyManager.NETWORK_TYPE_HSPA -> "3G HSPA"
        TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
        TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
        TelephonyManager.NETWORK_TYPE_CDMA -> "CDMA"
        TelephonyManager.NETWORK_TYPE_1xRTT -> "2G 1xRTT"
        TelephonyManager.NETWORK_TYPE_EHRPD -> "3G eHRPD"
        TelephonyManager.NETWORK_TYPE_HSPAP -> "3G HSPA+"
        TelephonyManager.NETWORK_TYPE_IDEN -> "iDEN"
        TelephonyManager.NETWORK_TYPE_GSM -> "2G GSM"
        TelephonyManager.NETWORK_TYPE_TD_SCDMA -> "3G TD-SCDMA"
        TelephonyManager.NETWORK_TYPE_IWLAN -> "Wi-Fi calling / IWLAN"
        else -> "Не определён (код $type)"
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
