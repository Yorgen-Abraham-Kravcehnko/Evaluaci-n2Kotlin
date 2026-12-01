package com.example.ev2rinconsur.data.remote.feriados

/**
 * Feriado tal como lo entrega la API externa Nager (v4).
 * Todos los campos son anulables: si la API cambia o omite uno, Gson no falla.
 */
data class FeriadoDto(
    val date: String? = null,             // "yyyy-MM-dd"
    val name: String? = null,             // nombre común en inglés
    val countryCode: String? = null,
    val nationalHoliday: Boolean? = null,
    val holidayTypes: List<String>? = null
)
