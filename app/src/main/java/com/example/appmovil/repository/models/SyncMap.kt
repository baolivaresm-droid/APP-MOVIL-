package com.example.appmovil.repository.models

import androidx.room.Entity

/**
 * Relaciona el id local de Room con el id remoto del backend.
 * Se usa para actualizar y eliminar en el servidor sin cambiar las PK locales.
 */
@Entity(tableName = "sync_map", primaryKeys = ["entidad", "localId"])
data class SyncMap(
    val entidad: String,
    val localId: Long,
    val remoteId: Long,
    val actualizadoEn: Long = System.currentTimeMillis()
)
