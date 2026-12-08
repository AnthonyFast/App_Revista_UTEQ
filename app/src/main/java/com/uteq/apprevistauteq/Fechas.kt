package com.uteq.apprevistauteq

import java.text.SimpleDateFormat
import java.util.Locale

object Fechas {
    private val entrada = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val salida = SimpleDateFormat(
        "d 'de' MMMM 'de' yyyy",
        Locale.forLanguageTag("es-ES")
    )

    fun bonita(valor: String): String {
        val limpio = valor.trim().take(10)
        if (limpio.length < 10) return valor.trim()
        return runCatching {
            salida.format(entrada.parse(limpio) ?: return valor.trim())
        }.getOrDefault(valor.trim())
    }
}
