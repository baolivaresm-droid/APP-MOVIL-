package com.example.appmovil.repository.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.appmovil.repository.models.SyncMap

@Dao
interface SyncMapDao {

    @Query("SELECT * FROM sync_map WHERE entidad = :entidad AND localId = :localId LIMIT 1")
    suspend fun get(entidad: String, localId: Long): SyncMap?

    @Query("SELECT * FROM sync_map WHERE entidad = :entidad")
    suspend fun getAll(entidad: String): List<SyncMap>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(map: SyncMap)

    @Query("DELETE FROM sync_map WHERE entidad = :entidad AND localId = :localId")
    suspend fun delete(entidad: String, localId: Long)

    @Query("DELETE FROM sync_map WHERE entidad = :entidad")
    suspend fun deleteEntidad(entidad: String)
}
