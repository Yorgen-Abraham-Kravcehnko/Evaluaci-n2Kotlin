package com.example.ev2rinconsur.data.repository

import com.example.ev2rinconsur.data.remote.feriados.FeriadoDto
import com.example.ev2rinconsur.data.remote.feriados.FeriadosApi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Feriado listo para mostrar. [fecha] va en formato "yyyy-MM-dd". */
data class Feriado(val fecha: String, val nombre: String)

/**
 * Obtiene los próximos feriados de Chile desde la API externa.
 * La fecha de hoy se inyecta para que las pruebas sean determinísticas.
 */
class FeriadosRepository(
    private val api: FeriadosApi,
    private val hoy: () -> String = { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) },
    private val pais: String = "CL"
) {

    /**
     * Devuelve hasta [limite] feriados desde hoy (incluido), ordenados por fecha.
     * Si en lo que queda del año hay menos que [limite], completa con el año siguiente.
     */
    suspend fun proximos(limite: Int = 3): Result<List<Feriado>> = runCatching {
        require(limite > 0) { "El límite debe ser mayor que 0" }
        val fechaHoy = hoy()
        val anio = fechaHoy.substring(0, 4).toInt()

        var lista = filtrar(api.feriadosDelAnio(pais, anio), fechaHoy)
        if (lista.size < limite) {
            lista = lista + filtrar(api.feriadosDelAnio(pais, anio + 1), fechaHoy)
        }
        lista.distinctBy { it.fecha to it.nombre }
            .sortedBy { it.fecha }
            .take(limite)
    }

    /** Descarta entradas incompletas y fechas pasadas. Las fechas ISO se comparan como texto. */
    private fun filtrar(dtos: List<FeriadoDto>, fechaHoy: String): List<Feriado> =
        dtos.mapNotNull { dto ->
            val fecha = dto.date?.takeIf { it.length >= 10 }?.substring(0, 10)
            val nombre = dto.name?.trim()?.takeIf { it.isNotEmpty() }
            if (fecha == null || nombre == null) null else Feriado(fecha, nombre)
        }.filter { it.fecha >= fechaHoy }
}
