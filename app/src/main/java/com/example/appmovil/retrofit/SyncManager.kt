package com.example.appmovil.retrofit

import android.content.Context
import com.example.appmovil.repository.data.AppDatabase
import com.example.appmovil.repository.models.Asignacion
import com.example.appmovil.repository.models.Empresa
import com.example.appmovil.repository.models.Informe
import com.example.appmovil.repository.models.Maquina
import com.example.appmovil.repository.models.Medicion
import com.example.appmovil.repository.models.Sucursal
import com.example.appmovil.repository.models.SyncMap
import com.example.appmovil.repository.models.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

data class SyncResumen(
    val usuarios: Int,
    val empresas: Int,
    val sucursales: Int,
    val maquinas: Int,
    val mediciones: Int,
    val informes: Int,
    val asignaciones: Int
) {
    val total: Int
        get() = usuarios + empresas + sucursales + maquinas + mediciones + informes + asignaciones

    fun mensaje(): String =
        "Sincronizado: $usuarios usuarios, $empresas empresas, $sucursales sucursales, " +
            "$maquinas maquinas, $mediciones mediciones, $informes informes y " +
            "$asignaciones asignaciones."
}

/**
 * Sincroniza Room -> BackendInduztek.
 *
 * Room sigue siendo la fuente local (offline-first). Cada entidad local guarda
 * en sync_map el id que le asigno el backend para poder actualizarla o borrarla
 * sin cambiar las PK locales.
 */
class SyncManager(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val api = ApiClient.induztek
    private val syncMap = db.syncMapDao()

    suspend fun sincronizar(): Result<SyncResumen> = withContext(Dispatchers.IO) {
        runCatching {
            val usuarios = db.usuarioDao().getAllUsuarios().first()
            val empresas = db.empresaDao().getAllEmpresas().first()
            val sucursales = db.sucursalDao().getAllSucursales().first()
            val maquinas = db.maquinaDao().getAllMaquinas().first()
            val mediciones = db.medicionDao().getAllMediciones().first()
            val informes = db.informeDao().getAllInformes().first()
            val asignaciones = db.asignacionDao().getAllAsignaciones().first()

            val remUsuarios = api.getUsuarios()
                .associateBy { it.email.trim().lowercase() }
                .toMutableMap()
            val remEmpresas = api.getEmpresas()
                .associateBy { it.rut.trim() }
                .toMutableMap()
            val remSucursales = api.getSucursales().toMutableList()
            val remMaquinas = api.getMaquinas().toMutableList()
            val remMediciones = api.getMediciones().toMutableList()
            val remInformes = api.getInformes().toMutableList()
            val remAsignaciones = api.getAsignaciones().toMutableList()

            usuarios.forEach { local ->
                val remoto = subirUsuario(local, remUsuarios)
                remUsuarios[local.email.trim().lowercase()] = remoto
            }
            empresas.forEach { local ->
                val remoto = subirEmpresa(local, remEmpresas)
                remEmpresas[local.rut.trim()] = remoto
            }
            sucursales.forEach { local ->
                val remoto = subirSucursal(local, remSucursales)
                remSucursales.removeAll { it.id == remoto.id }
                remSucursales.add(remoto)
            }
            maquinas.forEach { local ->
                val remoto = subirMaquina(local, remMaquinas)
                remMaquinas.removeAll { it.id == remoto.id }
                remMaquinas.add(remoto)
            }
            mediciones.forEach { local ->
                val remoto = subirMedicion(local)
                remMediciones.removeAll { it.id == remoto.id }
                remMediciones.add(remoto)
            }
            informes.forEach { local ->
                val remoto = subirInforme(local, remInformes)
                remInformes.removeAll { it.id == remoto.id }
                remInformes.add(remoto)
            }
            asignaciones.forEach { local ->
                subirAsignacion(local, remAsignaciones)
            }

            SyncResumen(
                usuarios = usuarios.size,
                empresas = empresas.size,
                sucursales = sucursales.size,
                maquinas = maquinas.size,
                mediciones = mediciones.size,
                informes = informes.size,
                asignaciones = asignaciones.size
            )
        }
    }

    private suspend fun subirUsuario(
        local: Usuario,
        remotos: Map<String, Usuario>
    ): Usuario {
        val clave = local.email.trim().lowercase()
        syncMap.get("usuario", local.id)?.let { map ->
            return api.actualizarUsuario(map.remoteId, local)
        }
        remotos[clave]?.id?.let { remotoId ->
            guardarMapa("usuario", local.id, remotoId)
            return remotos.getValue(clave)
        }
        val creado = api.crearUsuario(local)
        guardarMapa("usuario", local.id, creado.id)
        return creado
    }

    private suspend fun subirEmpresa(
        local: Empresa,
        remotos: Map<String, Empresa>
    ): Empresa {
        val clave = local.rut.trim()
        syncMap.get("empresa", local.id)?.let { map ->
            return api.actualizarEmpresa(map.remoteId, local)
        }
        remotos[clave]?.id?.let { remotoId ->
            guardarMapa("empresa", local.id, remotoId)
            return remotos.getValue(clave)
        }
        val creada = api.crearEmpresa(local)
        guardarMapa("empresa", local.id, creada.id)
        return creada
    }

    private suspend fun subirSucursal(
        local: Sucursal,
        remotos: List<Sucursal>
    ): Sucursal {
        val remEmpresaId = requerirRemoto("empresa", local.empresaId)
        val payload = local.copy(empresaId = remEmpresaId)
        syncMap.get("sucursal", local.id)?.let { map ->
            return api.actualizarSucursal(map.remoteId, payload)
        }
        val existente = remotos.firstOrNull {
            it.empresaId == remEmpresaId && it.nombre.equals(local.nombre, ignoreCase = true)
        }
        if (existente != null) {
            guardarMapa("sucursal", local.id, existente.id)
            return existente
        }
        val creada = api.crearSucursal(payload)
        guardarMapa("sucursal", local.id, creada.id)
        return creada
    }

    private suspend fun subirMaquina(
        local: Maquina,
        remotos: List<Maquina>
    ): Maquina {
        val remSucursalId = requerirRemoto("sucursal", local.sucursalId)
        val remCreador = if (local.creadoPor > 0L) {
            syncMap.get("usuario", local.creadoPor)?.remoteId ?: 0L
        } else {
            0L
        }
        val payload = local.copy(sucursalId = remSucursalId, creadoPor = remCreador)
        syncMap.get("maquina", local.id)?.let { map ->
            return api.actualizarMaquina(map.remoteId, payload)
        }
        val existente = remotos.firstOrNull {
            it.sucursalId == remSucursalId && it.codigo.equals(local.codigo, ignoreCase = true)
        }
        if (existente != null) {
            guardarMapa("maquina", local.id, existente.id)
            return existente
        }
        val creada = api.crearMaquina(payload)
        guardarMapa("maquina", local.id, creada.id)
        return creada
    }

    private suspend fun subirMedicion(local: Medicion): MedicionDto {
        val remMaquinaId = requerirRemoto("maquina", local.maquinaId)
        val remUsuarioId = local.usuarioId?.let {
            syncMap.get("usuario", it)?.remoteId
        }
        val payload = MedicionDto(
            maquinaId = remMaquinaId,
            usuarioId = remUsuarioId,
            valores = local.valores,
            observaciones = local.observaciones,
            fechaHora = local.fechaHora,
            precio = local.precio,
            condiciones = local.condiciones
        )
        syncMap.get("medicion", local.id)?.let { map ->
            return api.actualizarMedicion(map.remoteId, payload.copy(id = map.remoteId))
        }
        val creada = api.crearMedicion(payload)
        guardarMapa("medicion", local.id, creada.id ?: error("El backend no devolvió id de medición"))
        return creada
    }

    private suspend fun subirInforme(
        local: Informe,
        remotos: List<InformeDto>
    ): InformeDto {
        val remMedicionId = requerirRemoto("medicion", local.medicionId)
        val remEmpresaId = requerirRemoto("empresa", local.empresaId)
        val remSucursalId = requerirRemoto("sucursal", local.sucursalId)
        val remMaquinaId = requerirRemoto("maquina", local.maquinaId)
        val remUsuarioId = requerirRemoto("usuario", local.usuarioId)
        val payload = InformeDto(
            medicionId = remMedicionId,
            empresaId = remEmpresaId,
            sucursalId = remSucursalId,
            maquinaId = remMaquinaId,
            usuarioId = remUsuarioId,
            codigo = local.codigo,
            categoria = local.categoria,
            valores = local.valores,
            observaciones = local.observaciones,
            precio = local.precio,
            fechaHora = local.fechaHora,
            previaValores = local.previaValores,
            previaFecha = local.previaFecha,
            condiciones = local.condiciones
        )
        syncMap.get("informe", local.id)?.let { map ->
            return api.actualizarInforme(map.remoteId, payload.copy(id = map.remoteId))
        }
        val existente = remotos.firstOrNull { it.medicionId == remMedicionId }
        if (existente != null) {
            guardarMapa("informe", local.id, existente.id ?: error("El backend no devolvió id de informe"))
            return existente
        }
        val creado = api.crearInforme(payload)
        guardarMapa("informe", local.id, creado.id ?: error("El backend no devolvió id de informe"))
        return creado
    }

    private suspend fun subirAsignacion(
        local: Asignacion,
        remotos: List<Asignacion>
    ) {
        val remUsuarioId = requerirRemoto("usuario", local.usuarioId)
        val remSucursalId = requerirRemoto("sucursal", local.sucursalId)
        val clave = claveAsignacion(local.usuarioId, local.sucursalId)
        if (syncMap.get("asignacion", clave) != null) return
        val existente = remotos.firstOrNull {
            it.usuarioId == remUsuarioId && it.sucursalId == remSucursalId
        }
        if (existente != null) {
            guardarMapa("asignacion", clave, 0L)
            return
        }
        api.crearAsignacion(Asignacion(remUsuarioId, remSucursalId))
        guardarMapa("asignacion", clave, 0L)
    }

    suspend fun eliminarUsuario(localId: Long) = eliminar("usuario", localId) {
        api.eliminarUsuario(it)
    }

    suspend fun eliminarEmpresa(localId: Long) = eliminar("empresa", localId) {
        api.eliminarEmpresa(it)
    }

    suspend fun eliminarSucursal(localId: Long) = eliminar("sucursal", localId) {
        api.eliminarSucursal(it)
    }

    suspend fun eliminarMaquina(localId: Long) = eliminar("maquina", localId) {
        api.eliminarMaquina(it)
    }

    suspend fun eliminarMedicion(localId: Long) = eliminar("medicion", localId) {
        api.eliminarMedicion(it)
    }

    suspend fun eliminarInforme(localId: Long) = eliminar("informe", localId) {
        api.eliminarInforme(it)
    }

    suspend fun eliminarAsignacion(usuarioId: Long, sucursalId: Long) {
        withContext(Dispatchers.IO) {
            runCatching {
                val remUsuario = syncMap.get("usuario", usuarioId)?.remoteId ?: return@runCatching
                val remSucursal = syncMap.get("sucursal", sucursalId)?.remoteId ?: return@runCatching
                api.eliminarAsignacion(remUsuario, remSucursal)
                syncMap.delete("asignacion", claveAsignacion(usuarioId, sucursalId))
            }
        }
    }

    private suspend fun eliminar(
        entidad: String,
        localId: Long,
        borrarRemoto: suspend (Long) -> Unit
    ) {
        withContext(Dispatchers.IO) {
            runCatching {
                syncMap.get(entidad, localId)?.let { borrarRemoto(it.remoteId) }
                syncMap.delete(entidad, localId)
            }
        }
    }

    private suspend fun requerirRemoto(entidad: String, localId: Long): Long =
        syncMap.get(entidad, localId)?.remoteId
            ?: error("Falta sincronizar $entidad local $localId antes de subir esta entidad")

    private suspend fun guardarMapa(entidad: String, localId: Long, remoteId: Long) {
        syncMap.upsert(SyncMap(entidad = entidad, localId = localId, remoteId = remoteId))
    }

    private fun claveAsignacion(usuarioId: Long, sucursalId: Long): Long =
        usuarioId * 1_000_000L + sucursalId
}
