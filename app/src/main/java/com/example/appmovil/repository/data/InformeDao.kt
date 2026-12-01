package com.example.appmovil.repository.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.appmovil.repository.models.Informe
import kotlinx.coroutines.flow.Flow

@Dao
interface InformeDao {
    @Query("SELECT * FROM informes ORDER BY fechaHora DESC, id DESC")
    fun getAllInformes(): Flow<List<Informe>>

    @Query("SELECT * FROM informes WHERE id = :id")
    suspend fun getInformeById(id: Long): Informe?

    @Query("SELECT * FROM informes WHERE medicionId = :medicionId LIMIT 1")
    suspend fun getInformeByMedicion(medicionId: Long): Informe?

    @Query("SELECT * FROM informes WHERE maquinaId = :maquinaId")
    suspend fun getInformesByMaquina(maquinaId: Long): List<Informe>

    @Query("SELECT * FROM informes WHERE empresaId = :empresaId")
    suspend fun getInformesByEmpresa(empresaId: Long): List<Informe>

    @Query("SELECT * FROM informes WHERE sucursalId = :sucursalId")
    suspend fun getInformesBySucursal(sucursalId: Long): List<Informe>

    @Query("SELECT * FROM informes WHERE usuarioId = :usuarioId")
    suspend fun getInformesByUsuario(usuarioId: Long): List<Informe>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInforme(informe: Informe): Long

    @Update
    suspend fun updateInforme(informe: Informe)

    @Query("DELETE FROM informes WHERE id = :id")
    suspend fun deleteInforme(id: Long)
}
