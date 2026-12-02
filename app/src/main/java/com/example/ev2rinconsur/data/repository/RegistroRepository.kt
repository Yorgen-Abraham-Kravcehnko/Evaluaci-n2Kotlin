package com.example.ev2rinconsur.data.repository

import com.example.ev2rinconsur.data.local.registro.RegistroAccesoDao
import com.example.ev2rinconsur.data.local.registro.RegistroAccesoEntity
import com.example.ev2rinconsur.data.remote.visitantes.VisitantesApi
import com.example.ev2rinconsur.data.remote.visitantes.aDto
import com.example.ev2rinconsur.data.remote.visitantes.aEntidad
import kotlinx.coroutines.flow.Flow

/**
 * El backend es la fuente de verdad y Room es la copia local que pinta la interfaz.
 * Cada escritura va primero al microservicio; si responde, se refleja en Room.
 * Si el servidor falla, la excepción sube al ViewModel y Room no cambia,
 * así la app nunca muestra datos que el backend no tiene.
 */
class RegistroRepository(
    private val dao: RegistroAccesoDao,
    private val api: VisitantesApi
) {

    val registros: Flow<List<RegistroAccesoEntity>> = dao.getAll()

    /** Recepción: reemplaza la copia local por lo que tiene el backend. */
    suspend fun sincronizar() {
        val remotos = api.listar().map { it.aEntidad() }
        dao.deleteAll()
        dao.insertAll(remotos)
    }

    /** Envío: crea en el backend y guarda en Room con el id asignado por el servidor. */
    suspend fun agregar(
        acceso: String,
        turno: String,
        compro: Boolean,
        sexo: String,
        rangoEtario: String,
        fecha: String,
        hora: String
    ): Long {
        val nuevo = RegistroAccesoEntity(
            acceso = acceso,
            turno = turno,
            compro = compro,
            sexo = sexo,
            rangoEtario = rangoEtario,
            fecha = fecha,
            hora = hora
        )
        val creado = api.crear(nuevo.aDto()).aEntidad()
        dao.insert(creado)
        return creado.id
    }

    /** Actualización: PUT en el backend y luego en Room. */
    suspend fun actualizar(registro: RegistroAccesoEntity) {
        val actualizado = api.actualizar(registro.id, registro.aDto()).aEntidad()
        dao.update(actualizado)
    }

    /** Eliminación: DELETE en el backend; 404 cuenta como ya eliminado. */
    suspend fun eliminar(registro: RegistroAccesoEntity) {
        val respuesta = api.eliminar(registro.id)
        if (!respuesta.isSuccessful && respuesta.code() != 404) {
            throw IllegalStateException("El servidor respondió ${respuesta.code()} al eliminar")
        }
        dao.delete(registro)
    }
}
