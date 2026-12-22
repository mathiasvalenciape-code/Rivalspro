package com.opticore

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class AjustesActivity : Activity() {
    private lateinit var box: LinearLayout

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val sv = ScrollView(this)
        box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        val p = (16 * resources.displayMetrics.density).toInt()
        box.setPadding(p, p * 2, p, p)
        sv.addView(box)
        setContentView(sv)
        draw()
    }

    private fun tv(t: String, sz: Float = 15f, bold: Boolean = false): TextView {
        val v = TextView(this)
        v.text = t
        v.textSize = sz
        if (bold) v.setTypeface(v.typeface, Typeface.BOLD)
        v.setPadding(0, 10, 0, 6)
        return v
    }

    private fun tier(l: Int): String = when {
        l == 1 -> "Máximos FPS (todo al mínimo)"
        l <= 4 -> "Competitivo"
        l <= 7 -> "Equilibrado"
        else -> "Máxima calidad"
    }

    private fun sw(label: String, key: String, def: Boolean) {
        val s = Switch(this)
        s.text = label
        s.isChecked = Config.b(this, key, def)
        s.setOnCheckedChangeListener { _, v -> Config.put(this, key, v) }
        box.addView(s)
    }

    private fun cur(key: String, def: Any): Any = when (def) {
        is Int -> Config.i(this, key, def)
        is Float -> Config.f(this, key, def)
        else -> Config.s(this, key, def.toString())
    }

    private fun choice(title: String, key: String, def: Any, opts: List<Pair<String, Any>>) {
        box.addView(tv(title, 15f, true))
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        val c = cur(key, def)
        opts.forEach { (name, v) ->
            val bt = Button(this)
            bt.text = if (v == c) "● $name" else name
            bt.textSize = 12f
            bt.setOnClickListener { Config.put(this, key, v); draw() }
            row.addView(bt, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        box.addView(row)
    }

    private fun preset(n: String) {
        val c = this
        when (n) {
            "fps" -> {
                Config.put(c, "graficos", 1)
                Config.put(c, "res_modo", "predefinida")
                Config.put(c, "res_pct", 75)
                Config.put(c, "estirar", true)
                Config.put(c, "estirar_relacion", "4:3")
                Config.put(c, "animaciones", 0f)
            }
            "equilibrado" -> {
                Config.put(c, "graficos", 5)
                Config.put(c, "res_modo", "original")
                Config.put(c, "res_pct", 100)
                Config.put(c, "estirar", false)
                Config.put(c, "animaciones", 0.5f)
            }
            else -> {
                Config.put(c, "graficos", 9)
                Config.put(c, "res_modo", "original")
                Config.put(c, "res_pct", 100)
                Config.put(c, "estirar", false)
                Config.put(c, "animaciones", 1f)
            }
        }
        Config.put(c, "perfil", n)
        draw()
    }

    private fun draw() {
        box.removeAllViews()
        box.addView(tv("Ajustes de Roblox", 24f, true))
        box.addView(tv("Elige cómo quieres tu Roblox. Se guarda solo y se aplica con la optimización.", 13f))

        box.addView(tv("Perfiles rápidos", 18f, true))
        val r = LinearLayout(this)
        r.orientation = LinearLayout.HORIZONTAL
        listOf("Máximos FPS" to "fps", "Equilibrado" to "equilibrado", "Calidad" to "calidad").forEach { (n, k) ->
            val bt = Button(this)
            bt.text = if (Config.s(this, "perfil", "equilibrado") == k) "● $n" else n
            bt.textSize = 12f
            bt.setOnClickListener { preset(k) }
            r.addView(bt, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        box.addView(r)

        box.addView(tv("Gráficos", 18f, true))
        val lv = Config.i(this, "graficos", 5)
        val lab = tv("Nivel $lv de 10 — ${tier(lv)}", 14f)
        val sb = SeekBar(this)
        sb.max = 9
        sb.progress = lv - 1
        sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                val l = p + 1
                lab.text = "Nivel $l de 10 — ${tier(l)}"
                Config.put(this@AjustesActivity, "graficos", l)
                Config.put(this@AjustesActivity, "perfil", "personalizado")
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        box.addView(lab)
        box.addView(sb)
        box.addView(tv("Nota: el nivel gráfico interno de Roblox se cambia dentro del juego.", 12f))

        box.addView(tv("Resolución", 18f, true))
        choice("Modo", "res_modo", "original",
            listOf("Original" to "original", "Reducida" to "predefinida", "Personalizada" to "personalizada"))
        val modo = Config.s(this, "res_modo", "original")
        if (modo == "predefinida") {
            choice("Porcentaje de la resolución", "res_pct", 100,
                listOf("90%" to 90, "75%" to 75, "60%" to 60, "50%" to 50))
        }
        if (modo == "personalizada") {
            val w = EditText(this)
            w.hint = "Ancho (px)"
            w.inputType = InputType.TYPE_CLASS_NUMBER
            w.setText(Config.i(this, "res_ancho", 0).toString())
            val h = EditText(this)
            h.hint = "Alto (px)"
            h.inputType = InputType.TYPE_CLASS_NUMBER
            h.setText(Config.i(this, "res_alto", 0).toString())
            box.addView(w)
            box.addView(h)
            val g = Button(this)
            g.text = "Guardar resolución"
            g.setOnClickListener {
                Config.put(this, "res_ancho", w.text.toString().toIntOrNull() ?: 0)
                Config.put(this, "res_alto", h.text.toString().toIntOrNull() ?: 0)
                Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show()
            }
            box.addView(g)
        }

        box.addView(tv("Pantalla estirada", 18f, true))
        sw("Activar pantalla estirada", "estirar", false)
        choice("Relación", "estirar_relacion", "4:3",
            listOf("4:3" to "4:3", "5:4" to "5:4", "16:10" to "16:10"))
        sw("Estirar solo al abrir Roblox", "estirar_auto", true)
        sw("Menú flotante", "menu_flotante", false)

        box.addView(tv("Modo partida", 18f, true))
        sw("Activar modo partida", "modo_partida", true)
        sw("Limpiar RAM antes de jugar", "limpiar_ram", true)
        sw("Cerrar apps de fondo", "cerrar_fondo", true)
        sw("Limpiar caché de Roblox", "limpiar_cache_roblox", false)
        sw("No molestar durante la partida", "no_molestar", true)

        box.addView(tv("Sistema", 18f, true))
        choice("Animaciones del sistema", "animaciones", 0.5f,
            listOf("Apagadas" to 0f, "0.5x" to 0.5f, "Normal" to 1f))
        choice("Segundos para revertir cambios", "segundos_reversion", 15,
            listOf("10 s" to 10, "15 s" to 15, "30 s" to 30))

        box.addView(tv("Esta pantalla solo guarda tus elecciones. Se aplican en las siguientes partes.", 12f))
    }
}
