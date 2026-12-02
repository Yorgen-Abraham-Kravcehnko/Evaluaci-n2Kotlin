package com.example.ev2rinconsur.data.remote.visitantes

import com.example.ev2rinconsur.data.local.registro.RegistroAccesoEntity

/**
 * Visitante tal como viaja entre la app y el microservicio.
 * Los nombres de campo coinciden con VisitanteRequest/VisitanteResponse del backend.
 */
data class VisitanteDto(
    val id: Long? = null,
    val acceso: String,
    val turno: String,
    val compro: Boolean,
    val sexo: String,
    val rangoEtario: String,
    val fecha: String,
    val hora: String
)

/** Lo que el backend devuelve se guarda en Room con el id del servidor. */
fun VisitanteDto.aEntidad(): RegistroAccesoEntity = RegistroAccesoEntity(
    id = id ?: 0L,
    acceso = acceso,
    turno = turno,
    compro = compro,
    sexo = sexo,
    rangoEtario = rangoEtario,
    fecha = fecha,
    hora = hora
)

/** El id no se envía: en POST lo asigna el backend y en PUT va en la URL. */
fun RegistroAccesoEntity.aDto(): VisitanteDto = VisitanteDto(
    acceso = acceso,
    turno = turno,
    compro = compro,
    sexo = sexo,
    rangoEtario = rangoEtario,
    fecha = fecha,
    hora = hora
)
