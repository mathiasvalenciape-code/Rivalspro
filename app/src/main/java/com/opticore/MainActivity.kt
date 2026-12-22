package com.opticore

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var box: LinearLayout
    private val roblox = "com.roblox.client"

    private val plan = "1. Pantalla principal ✅\n2. Configuración\n3. Pantalla de ajustes\n" +
        "4. Shizuku\n5. Resolución\n6. Pantalla estirada\n7. Modo partida\n8. Menú flotante y volver a normal"

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val sv = ScrollView(this)
        box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        val p = (16 * resources.displayMetrics.density).toInt()
        box.setPadding(p, p * 2, p, p)
        sv.addView(box)
        setContentView(sv)
    }

    override fun onResume() {
        super.onResume()
        draw()
    }

    private fun tv(t: String, sz: Float = 15f, bold: Boolean = false): TextView {
        val v = TextView(this)
        v.text = t
        v.textSize = sz
        if (bold) v.setTypeface(v.typeface, Typeface.BOLD)
        v.setPadding(0, 8, 0, 8)
        return v
    }

    private fun btn(t: String, f: () -> Unit): Button {
        val x = Button(this)
        x.text = t
        x.setOnClickListener { f() }
        return x
    }

    private fun robloxInfo(): String = try {
        val pi = packageManager.getPackageInfo(roblox, 0)
        "Instalado (versión ${pi.versionName})"
    } catch (e: Exception) {
        "No instalado"
    }

    private fun temp(): Float {
        val i = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return (i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
    }

    private fun conexion(): String {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return "Sin conexión"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Datos móviles"
            else -> "Otra conexión"
        }
    }

    private fun abrirRoblox() {
        val i = packageManager.getLaunchIntentForPackage(roblox)
        if (i != null) startActivity(i)
        else Toast.makeText(this, "Roblox no está instalado", Toast.LENGTH_SHORT).show()
    }

    private fun draw() {
        box.removeAllViews()
        box.addView(tv("Roblox más FPS", 26f, true))
        box.addView(tv("Optimizador para Roblox Rivals. Nada cambia si tú no lo pides.", 13f))
        box.addView(tv("Estado", 18f, true))
        box.addView(tv("Roblox: ${robloxInfo()}"))
        val t = temp()
        val aviso = if (t >= 40f) "  ⚠️ Caliente: déjalo enfriar antes de jugar" else "  ✅ Normal"
        box.addView(tv("Temperatura: ${"%.1f".format(t)} °C$aviso"))
        box.addView(tv("Conexión: ${conexion()}"))
        box.addView(btn("Abrir Roblox") { abrirRoblox() })
        box.addView(btn("Actualizar estado") { draw() })
        box.addView(tv("Plan", 18f, true))
        box.addView(tv(plan, 14f))
    }
}
