package com.opticore

import android.content.Context
import android.content.SharedPreferences

object Config {
    private fun sp(c: Context): SharedPreferences =
        c.getSharedPreferences("rbx_config", Context.MODE_PRIVATE)

    fun s(c: Context, k: String, d: String): String = sp(c).getString(k, d) ?: d
    fun i(c: Context, k: String, d: Int): Int = sp(c).getInt(k, d)
    fun f(c: Context, k: String, d: Float): Float = sp(c).getFloat(k, d)
    fun b(c: Context, k: String, d: Boolean): Boolean = sp(c).getBoolean(k, d)

    fun put(c: Context, k: String, v: Any) {
        val e = sp(c).edit()
        when (v) {
            is String -> e.putString(k, v)
            is Int -> e.putInt(k, v)
            is Float -> e.putFloat(k, v)
            is Boolean -> e.putBoolean(k, v)
        }
        e.apply()
    }

    private fun yn(v: Boolean) = if (v) "Sí" else "No"

    fun resumen(c: Context): String =
        "Perfil: ${s(c, "perfil", "equilibrado")}\n" +
        "Gráficos: ${i(c, "graficos", 5)} de 10\n" +
        "Resolución: ${s(c, "res_modo", "original")} (${i(c, "res_pct", 100)}%)\n" +
        "Pantalla estirada: ${yn(b(c, "estirar", false))} (${s(c, "estirar_relacion", "4:3")})\n" +
        "Estirar solo al abrir Roblox: ${yn(b(c, "estirar_auto", true))}\n" +
        "Menú flotante: ${yn(b(c, "menu_flotante", false))}\n" +
        "Modo partida: ${yn(b(c, "modo_partida", true))}\n" +
        "Limpiar RAM: ${yn(b(c, "limpiar_ram", true))}\n" +
        "Cerrar apps de fondo: ${yn(b(c, "cerrar_fondo", true))}\n" +
        "Limpiar caché de Roblox: ${yn(b(c, "limpiar_cache_roblox", false))}\n" +
        "No molestar: ${yn(b(c, "no_molestar", true))}\n" +
        "Animaciones: ${f(c, "animaciones", 0.5f)}x\n" +
        "Segundos para revertir: ${i(c, "segundos_reversion", 15)}"
}
