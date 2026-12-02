package com.example.appmovil.view.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appmovil.repository.models.Asignacion
import com.example.appmovil.repository.models.Empresa
import com.example.appmovil.repository.models.Informe
import com.example.appmovil.repository.models.Maquina
import com.example.appmovil.repository.models.Sucursal
import com.example.appmovil.repository.models.Usuario
import com.example.appmovil.repository.models.ESTADO_APROBADO
import com.example.appmovil.repository.models.ESTADO_PENDIENTE
import com.example.appmovil.repository.models.ESTADO_RECHAZADO
import com.example.appmovil.view.utils.InformePdf
import com.example.appmovil.view.utils.categoriasMaquina
import com.example.appmovil.viewmodels.AdminViewModel
import com.example.appmovil.viewmodels.Validaciones
import com.example.appmovil.viewmodels.InformeViewModel
import com.example.appmovil.retrofit.SyncUiState
import com.example.appmovil.retrofit.SyncViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// Panel de administración de Induztek.
// Cuatro secciones: cuentas de técnicos, empresas, maquinaria registrada e
// historial de protocolos emitidos.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    adminViewModel: AdminViewModel,
    informeViewModel: InformeViewModel,
    syncViewModel: SyncViewModel,
    onNavigateToEmpresa: (Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val syncState by syncViewModel.uiState.collectAsStateWithLifecycle()
    val tecnicos by adminViewModel.tecnicos.collectAsStateWithLifecycle()
    val empresas by adminViewModel.empresas.collectAsStateWithLifecycle()
    val sucursales by adminViewModel.sucursales.collectAsStateWithLifecycle()
    val maquinas by adminViewModel.maquinas.collectAsStateWithLifecycle()
    val asignaciones by adminViewModel.asignaciones.collectAsStateWithLifecycle()
    val informes by informeViewModel.informes.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf(0) }

    var showAddEmpresa by remember { mutableStateOf(false) }
    var showAddMaquina by remember { mutableStateOf(false) }
    var showEditEmpresa by remember { mutableStateOf(false) }
    var empresaEditando by remember { mutableStateOf<Empresa?>(null) }
    var showEditMaquina by remember { mutableStateOf(false) }
    var maquinaEditando by remember { mutableStateOf<Maquina?>(null) }
    var showEditTecnico by remember { mutableStateOf(false) }
    var tecnicoEditando by remember { mutableStateOf<Usuario?>(null) }
    var showEditInforme by remember { mutableStateOf(false) }
    var informeEditando by remember { mutableStateOf<Informe?>(null) }
    var aEliminar by remember { mutableStateOf<Pair<String, Long>?>(null) }
    var informeAEliminar by remember { mutableStateOf<Informe?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(bottom = 80.dp)) {
            SyncServerCard(
                state = syncState,
                onSync = { syncViewModel.sincronizar() },
                onDismiss = { syncViewModel.limpiarMensaje() }
            )
            PrimaryScrollableTabRow(
                selectedTabIndex = tab,
                edgePadding = 8.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    text = { Text("Técnicos (${tecnicos.count { it.estado == ESTADO_PENDIENTE }})") }
                )
                Tab(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    text = { Text("Empresas") }
                )
                Tab(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    text = { Text("Maquinaria (${maquinas.size})") }
                )
                Tab(
                    selected = tab == 3,
                    onClick = { tab = 3 },
                    text = { Text("Informes (${informes.size})") }
                )
            }

            when (tab) {
                0 -> ListaTecnicos(
                    tecnicos = tecnicos,
                    asignaciones = asignaciones,
                    onAprobar = { adminViewModel.aprobar(it) },
                    onRechazar = { adminViewModel.rechazar(it) },
                    onEditar = { id ->
                        tecnicos.find { it.id == id }?.let {
                            tecnicoEditando = it
                            showEditTecnico = true
                        }
                    },
                    onEliminar = { aEliminar = "Técnico" to it }
                )
                1 -> ListaEmpresas(
                    empresas = empresas,
                    onNavigateToEmpresa = onNavigateToEmpresa,
                    onEditar = { id ->
                        empresas.find { it.id == id }?.let { 
                            empresaEditando = it 
                            showEditEmpresa = true 
                        }
                    },
                    onEliminar = { aEliminar = "Empresa" to it }
                )
                2 -> ListaMaquinas(
                    maquinas = maquinas,
                    sucursales = sucursales,
                    onAprobar = { adminViewModel.aprobarMaquina(it) },
                    onRechazar = { adminViewModel.rechazarMaquina(it) },
                    onEditar = { id ->
                        maquinas.find { it.id == id }?.let {
                            maquinaEditando = it
                            showEditMaquina = true
                        }
                    },
                    onEliminar = { aEliminar = "Máquina" to it }
                )
                else -> ListaInformes(
                    informes = informes,
                    empresas = empresas,
                    sucursales = sucursales,
                    onCompartir = { informe ->
                        val archivo = File(informe.pdfPath)
                        if (archivo.exists()) {
                            compartirInforme(context, archivo, informe.codigo)
                        } else {
                            Toast.makeText(
                                context,
                                "El archivo del protocolo ya no está en el dispositivo",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    onEditar = { informe ->
                        informeEditando = informe
                        showEditInforme = true
                    },
                    onEliminar = { informeAEliminar = it }
                )
            }
        }

        // Botón flotante según la sección: empresas o maquinaria
        when (tab) {
            1 -> ExtendedFloatingActionButton(
                onClick = { showAddEmpresa = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Agregar empresa") }
            )
            2 -> ExtendedFloatingActionButton(
                onClick = { showAddMaquina = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Agregar maquinaria") }
            )
        }
    }

    // ---- Diálogos ----
    if (showAddEmpresa) {
        AgregarEmpresaDialog(
            empresa = null,
            onDismiss = { showAddEmpresa = false },
            onConfirm = { nombre, rut ->
                adminViewModel.guardarEmpresa(nombre, rut)
                showAddEmpresa = false
            }
        )
    }

    if (showEditEmpresa) {
        AgregarEmpresaDialog(
            empresa = empresaEditando,
            onDismiss = { showEditEmpresa = false },
            onConfirm = { nombre, rut ->
                empresaEditando?.let { adminViewModel.editarEmpresa(it.id, nombre, rut) }
                showEditEmpresa = false
            }
        )
    }

    if (showAddMaquina) {
        AgregarMaquinaAdminDialog(
            maquina = null,
            sucursales = sucursales,
            onDismiss = { showAddMaquina = false },
            onConfirm = { _id, sucursalId, categoria, codigo ->
                adminViewModel.guardarMaquina(sucursalId, categoria, codigo) {
                    Toast.makeText(
                        context,
                        "Ese código ya existe en esa sucursal",
                        Toast.LENGTH_LONG
                    ).show()
                }
                showAddMaquina = false
            }
        )
    }

    if (showEditMaquina) {
        AgregarMaquinaAdminDialog(
            maquina = maquinaEditando,
            sucursales = sucursales,
            onDismiss = { showEditMaquina = false },
            onConfirm = { id, sucursalId, categoria, codigo ->
                adminViewModel.editarMaquina(id, sucursalId, categoria, codigo) {
                    Toast.makeText(
                        context,
                        "No se pudo guardar: el código ya existe en esa sucursal",
                        Toast.LENGTH_LONG
                    ).show()
                }
                showEditMaquina = false
            }
        )
    }

    if (showEditTecnico) {
        EditarTecnicoDialog(
            tecnico = tecnicoEditando,
            onDismiss = { showEditTecnico = false },
            onConfirm = { nombre, email, telefono, estado ->
                tecnicoEditando?.let {
                    adminViewModel.editarTecnico(
                        usuarioId = it.id,
                        nombre = nombre,
                        email = email,
                        telefono = telefono,
                        estado = estado
                    ) {
                        Toast.makeText(
                            context,
                            "No se pudo guardar: el correo ya está registrado",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                showEditTecnico = false
            }
        )
    }

    if (showEditInforme) {
        EditarInformeDialog(
            informe = informeEditando,
            onDismiss = { showEditInforme = false },
            onConfirm = { valores, observaciones, precioTexto ->
                val informe = informeEditando
                if (informe != null) {
                    val empresa = empresas.find { it.id == informe.empresaId }
                    val sucursal = sucursales.find { it.id == informe.sucursalId }
                    val tecnico = tecnicos.find { it.id == informe.usuarioId }
                    val precio = Validaciones.precioNumero(precioTexto)
                    val actualizado = informe.copy(
                        valores = valores,
                        observaciones = observaciones,
                        precio = precio
                    )
                    scope.launch {
                        try {
                            val nuevoPdf = withContext(Dispatchers.IO) {
                                InformePdf.generar(
                                    context = context,
                                    datos = InformePdf.DatosInforme(
                                        empresaNombre = empresa?.nombre.orEmpty(),
                                        empresaRut = empresa?.rut.orEmpty(),
                                        sucursalNombre = sucursal?.nombre.orEmpty(),
                                        sucursalDireccion = sucursal?.direccion.orEmpty(),
                                        sucursalComuna = sucursal?.comuna.orEmpty(),
                                        sucursalTelefono = sucursal?.telefono.orEmpty(),
                                        tecnicoNombre = tecnico?.nombre.orEmpty(),
                                        tecnicoEmail = tecnico?.email.orEmpty(),
                                        categoria = informe.categoria,
                                        codigo = informe.codigo,
                                        actualValores = valores,
                                        actualObs = observaciones,
                                        actualFecha = informe.fechaHora,
                                        actualPrecio = precio,
                                        previaValores = informe.previaValores,
                                        previaFecha = informe.previaFecha,
                                        fotoEvidencia = informe.fotoPath
                                    )
                                )
                            }
                            runCatching { File(informe.pdfPath).delete() }
                            informeViewModel.actualizar(
                                actualizado.copy(pdfPath = nuevoPdf.absolutePath)
                            )
                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    context,
                                    "Informe actualizado y PDF regenerado",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    context,
                                    "No se pudo regenerar el PDF: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                }
                showEditInforme = false
            }
        )
    }

    aEliminar?.let { (tipo, id) ->
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            title = { Text("Eliminar $tipo") },
            text = {
                Text(
                    when (tipo) {
                        "Empresa" ->
                            "Se eliminará la empresa y todas sus sucursales, maquinaria e informes. ¿Continuar?"
                        "Sucursal" ->
                            "Se eliminará la sucursal y todo su contenido. ¿Continuar?"
                        "Técnico" ->
                            "Se eliminará el técnico, sus asignaciones y sus informes emitidos. " +
                                "Las mediciones se conservan como historial. ¿Continuar?"
                        "Máquina" ->
                            "Se eliminará la máquina junto con sus mediciones e informes. ¿Continuar?"
                        else -> "¿Continuar?"
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    when (tipo) {
                        "Empresa" -> adminViewModel.eliminarEmpresa(id)
                        "Sucursal" -> adminViewModel.eliminarSucursal(id)
                        "Técnico" -> adminViewModel.eliminarTecnico(id)
                        "Máquina" -> adminViewModel.eliminarMaquina(id)
                    }
                    aEliminar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { aEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    informeAEliminar?.let { informe ->
        AlertDialog(
            onDismissRequest = { informeAEliminar = null },
            title = { Text("Eliminar informe") },
            text = {
                Text(
                    "Se eliminará el informe ${informe.codigo} del ${informe.fechaHora} " +
                        "y su archivo PDF. La medición se conserva. ¿Continuar?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    informeViewModel.eliminar(informe) { informeAEliminar = null }
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { informeAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

// Comparte un protocolo ya emitido usando el FileProvider de la app.
private fun compartirInforme(context: android.content.Context, archivo: File, codigo: String) {
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        archivo
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Protocolo $codigo - Induztek")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir protocolo PDF"))
}

// ================= SECCIÓN 1: TÉCNICOS =================

@Composable
private fun SyncServerCard(
    state: SyncUiState,
    onSync: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CloudUpload,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.size(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sincronización con BackendInduztek",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Sube los datos locales al servidor Spring Boot.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = onSync, enabled = !state.sincronizando) {
                    if (state.sincronizando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Sincronizar")
                    }
                }
            }
            state.mensaje?.let { mensaje ->
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = mensaje,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.error) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = onDismiss) { Text("Ocultar") }
                }
            }
        }
    }
}

@Composable
private fun ListaTecnicos(
    tecnicos: List<Usuario>,
    asignaciones: List<Asignacion>,
    onAprobar: (Long) -> Unit,
    onRechazar: (Long) -> Unit,
    onEditar: (Long) -> Unit,
    onEliminar: (Long) -> Unit
) {
    val pendientes = tecnicos.count { it.estado == ESTADO_PENDIENTE }

    if (tecnicos.isEmpty()) {
        EstadoVacio(
            icono = Icons.Filled.Person,
            titulo = "Sin técnicos registrados",
            mensaje = "Cuando un técnico cree su cuenta en la app, aparecerá aquí para que puedas aprobarlo."
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "resumen") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = if (pendientes > 0) {
                        "$pendientes cuenta(s) esperando aprobación"
                    } else {
                        "Todas las cuentas están gestionadas"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        items(tecnicos, key = { it.id }) { tecnico ->
            TecnicoCard(
                tecnico = tecnico,
                sucursalesAsignadas = asignaciones.count { it.usuarioId == tecnico.id },
                onAprobar = { onAprobar(tecnico.id) },
                onRechazar = { onRechazar(tecnico.id) },
                onEditar = { onEditar(tecnico.id) },
                onEliminar = { onEliminar(tecnico.id) }
            )
        }
    }
}

@Composable
private fun TecnicoCard(
    tecnico: Usuario,
    sucursalesAsignadas: Int,
    onAprobar: () -> Unit,
    onRechazar: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Badge,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = tecnico.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                EstadoChip(estado = tecnico.estado)
            }

            Spacer(modifier = Modifier.height(8.dp))
            DatoLinea(icon = Icons.Filled.Email, texto = tecnico.email)
            if (tecnico.telefono.isNotBlank()) {
                DatoLinea(icon = Icons.Filled.Phone, texto = tecnico.telefono)
            }
            DatoLinea(
                icon = Icons.Filled.LocationOn,
                texto = "$sucursalesAsignadas sucursal(es) asignada(s)"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEditar) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Editar técnico",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Eliminar técnico",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (tecnico.estado == ESTADO_PENDIENTE) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onAprobar, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Aprobar")
                    }
                    OutlinedButton(onClick = onRechazar, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Rechazar")
                    }
                }
            }
        }
    }
}

// ================= SECCIÓN 2: EMPRESAS =================

@Composable
private fun ListaEmpresas(
    empresas: List<Empresa>,
    onNavigateToEmpresa: (Long) -> Unit,
    onEditar: (Long) -> Unit,
    onEliminar: (Long) -> Unit
) {
    if (empresas.isEmpty()) {
        EstadoVacio(
            icono = Icons.Filled.Business,
            titulo = "Sin empresas registradas",
            mensaje = "Agrega la primera empresa cliente para después cargar sus sucursales."
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(empresas, key = { it.id }) { empresa ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Business,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.size(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToEmpresa(empresa.id) }
                    ) {
                        Text(
                            text = empresa.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "RUT ${empresa.rut}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Toca para ver sus sucursales",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { onEditar(empresa.id) }) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Editar empresa",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { onEliminar(empresa.id) }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Eliminar empresa",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

// ================= SECCIÓN 3: MAQUINARIA =================

@Composable
private fun ListaMaquinas(
    maquinas: List<Maquina>,
    sucursales: List<Sucursal>,
    onAprobar: (Long) -> Unit,
    onRechazar: (Long) -> Unit,
    onEditar: (Long) -> Unit,
    onEliminar: (Long) -> Unit
) {
    if (maquinas.isEmpty()) {
        EstadoVacio(
            icono = Icons.Filled.Check,
            titulo = "Sin maquinaria registrada",
            mensaje = "Los equipos que propongan los técnicos en terreno aparecerán aquí para su validación."
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(maquinas, key = { it.id }) { maquina ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${maquina.categoria} · ${maquina.codigo}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = sucursales.firstOrNull { it.id == maquina.sucursalId }?.nombre
                                    .orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        EstadoChip(estado = maquina.estado)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onEditar(maquina.id) }) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Editar maquinaria",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onEliminar(maquina.id) }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Eliminar maquinaria",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                        if (maquina.estado == ESTADO_PENDIENTE) {
                            Button(onClick = { onAprobar(maquina.id) }, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Aprobar")
                            }
                            OutlinedButton(
                                onClick = { onRechazar(maquina.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Rechazar")
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= SECCIÓN 4: HISTORIAL DE INFORMES =================

@Composable
private fun ListaInformes(
    informes: List<Informe>,
    empresas: List<Empresa>,
    sucursales: List<Sucursal>,
    onCompartir: (Informe) -> Unit,
    onEditar: (Informe) -> Unit,
    onEliminar: (Informe) -> Unit
) {
    if (informes.isEmpty()) {
        EstadoVacio(
            icono = Icons.Filled.Description,
            titulo = "Sin protocolos emitidos",
            mensaje = "Cuando un técnico genere un protocolo en terreno, quedará registrado acá."
        )
        return
    }

    // Ordenado por empresa y, dentro de cada una, por sucursal.
    val porEmpresa = informes.groupBy { it.empresaId }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        porEmpresa.forEach { (empresaId, lista) ->
            val empresa = empresas.firstOrNull { it.id == empresaId }
            item(key = "empresa_$empresaId") {
                Text(
                    text = empresa?.nombre ?: "Empresa",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            lista.groupBy { it.sucursalId }.forEach { (sucursalId, deSucursal) ->
                val sucursal = sucursales.firstOrNull { it.id == sucursalId }
                item(key = "sucursal_${empresaId}_$sucursalId") {
                    Text(
                        text = "   ${sucursal?.nombre ?: "Sucursal"}",
                        style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(deSucursal, key = { it.id }) { informe ->
                    InformeCard(
                        informe = informe,
                        onCompartir = { onCompartir(informe) },
                        onEditar = { onEditar(informe) },
                        onEliminar = { onEliminar(informe) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InformeCard(
    informe: Informe,
    onCompartir: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.size(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${informe.categoria} · ${informe.codigo}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = informe.fechaHora,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = onCompartir) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("PDF")
                }
                IconButton(onClick = onEditar) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Editar informe",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Eliminar informe",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = informe.valores,
                style = MaterialTheme.typography.bodyMedium
            )
            if (informe.precio != null) {
                Text(
                    text = "Valor: ${formatearPrecio(informe.precio)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

// ================= DIÁLOGOS =================

@Composable
private fun AgregarEmpresaDialog(
    empresa: Empresa? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var nombre by remember { mutableStateOf(empresa?.nombre.orEmpty()) }
    var rut by remember { mutableStateOf(empresa?.rut.orEmpty()) }

    val nombreError = Validaciones.empresaNombre(nombre).takeIf { nombre.isNotBlank() }
    val rutError = Validaciones.rut(rut).takeIf { rut.isNotBlank() }
    val esValido = Validaciones.empresaNombre(nombre) == null && Validaciones.rut(rut) == null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (empresa == null) "Nueva empresa cliente" else "Editar empresa ${empresa.nombre}") },
        text = {
            Column {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre empresa *") },
                    placeholder = { Text("Ej: Jumbo") },
                    singleLine = true,
                    isError = nombreError != null,
                    supportingText = { nombreError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = rut,
                    onValueChange = { rut = it },
                    label = { Text("RUT *") },
                    placeholder = { Text("Ej: 76.123.456-7") },
                    singleLine = true,
                    isError = rutError != null,
                    supportingText = { rutError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(nombre.trim(), rut.trim()) }, enabled = esValido) {
                Text(if (empresa == null) "Agregar" else "Guardar cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun AgregarMaquinaAdminDialog(
    maquina: Maquina? = null,
    sucursales: List<Sucursal>,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long, String, String) -> Unit
) {
    var sucursalId by remember { mutableStateOf(maquina?.sucursalId ?: (sucursales.firstOrNull()?.id ?: 0L)) }
    var categoria by remember { mutableStateOf(maquina?.categoria ?: categoriasMaquina.first().nombre) }
    var codigo by remember { mutableStateOf(maquina?.codigo.orEmpty()) }
    var expandedSucursal by remember { mutableStateOf(false) }
    var expandedCategoria by remember { mutableStateOf(false) }

    val codigoError = Validaciones.codigoMaquina(codigo).takeIf { codigo.isNotBlank() }
    val esValido = sucursalId > 0L && Validaciones.codigoMaquina(codigo) == null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (maquina == null) "Registrar maquinaria" else "Editar maquinaria ${maquina.codigo}") },
        text = {
            Column {
                Box {
                    OutlinedTextField(
                        value = sucursales.firstOrNull { it.id == sucursalId }?.nombre.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sucursal *") },
                        trailingIcon = {
                            TextButton(onClick = { expandedSucursal = !expandedSucursal }) {
                                Text(if (expandedSucursal) "▲" else "▼")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = expandedSucursal,
                        onDismissRequest = { expandedSucursal = false }
                    ) {
                        sucursales.forEach { sucursal ->
                            DropdownMenuItem(
                                text = { Text(sucursal.nombre) },
                                onClick = {
                                    sucursalId = sucursal.id
                                    expandedSucursal = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    OutlinedTextField(
                        value = categoria,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría *") },
                        trailingIcon = {
                            TextButton(onClick = { expandedCategoria = !expandedCategoria }) {
                                Text(if (expandedCategoria) "▲" else "▼")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = expandedCategoria,
                        onDismissRequest = { expandedCategoria = false }
                    ) {
                        categoriasMaquina.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.nombre) },
                                onClick = {
                                    categoria = cat.nombre
                                    expandedCategoria = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = codigo,
                    onValueChange = { codigo = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' } },
                    label = { Text("Código del equipo *") },
                    placeholder = { Text("Ej: REL-123") },
                    singleLine = true,
                    isError = codigoError != null,
                    supportingText = { codigoError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(maquina?.id ?: -1L, sucursalId, categoria, codigo.trim()) },
                enabled = esValido
            ) { Text(if (maquina == null) "Registrar" else "Guardar cambios") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun EditarTecnicoDialog(
    tecnico: Usuario?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    if (tecnico == null) return

    var nombre by remember(tecnico.id) { mutableStateOf(tecnico.nombre) }
    var email by remember(tecnico.id) { mutableStateOf(tecnico.email) }
    var telefono by remember(tecnico.id) { mutableStateOf(tecnico.telefono.filter { it.isDigit() }) }
    var estado by remember(tecnico.id) { mutableStateOf(tecnico.estado) }
    var expandedEstado by remember { mutableStateOf(false) }

    val nombreError = Validaciones.nombre(nombre).takeIf { nombre.isNotBlank() }
    val emailError = Validaciones.email(email).takeIf { email.isNotBlank() }
    val telefonoError = Validaciones.telefono(telefono).takeIf { telefono.isNotBlank() }
    val esValido = Validaciones.nombre(nombre) == null &&
        Validaciones.email(email) == null &&
        Validaciones.telefono(telefono) == null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar técnico") },
        text = {
            Column {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre *") },
                    singleLine = true,
                    isError = nombreError != null,
                    supportingText = {
                        nombreError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo *") },
                    singleLine = true,
                    isError = emailError != null,
                    supportingText = {
                        emailError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it.filter { c -> c.isDigit() } },
                    label = { Text("Teléfono") },
                    singleLine = true,
                    isError = telefonoError != null,
                    supportingText = {
                        telefonoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    OutlinedTextField(
                        value = when (estado) {
                            ESTADO_APROBADO -> "Aprobado"
                            ESTADO_RECHAZADO -> "Rechazado"
                            else -> "Pendiente"
                        },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Estado") },
                        trailingIcon = {
                            TextButton(onClick = { expandedEstado = !expandedEstado }) {
                                Text(if (expandedEstado) "▲" else "▼")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = expandedEstado,
                        onDismissRequest = { expandedEstado = false }
                    ) {
                        listOf(ESTADO_PENDIENTE, ESTADO_APROBADO, ESTADO_RECHAZADO).forEach { valor ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when (valor) {
                                            ESTADO_APROBADO -> "Aprobado"
                                            ESTADO_RECHAZADO -> "Rechazado"
                                            else -> "Pendiente"
                                        }
                                    )
                                },
                                onClick = {
                                    estado = valor
                                    expandedEstado = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(nombre.trim(), email.trim(), telefono.trim(), estado) },
                enabled = esValido
            ) { Text("Guardar cambios") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun EditarInformeDialog(
    informe: Informe?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    if (informe == null) return

    var valores by remember(informe.id) { mutableStateOf(informe.valores) }
    var observaciones by remember(informe.id) { mutableStateOf(informe.observaciones) }
    var precio by remember(informe.id) {
        mutableStateOf(informe.precio?.let { Validaciones.precioParaEdicion(it) }.orEmpty())
    }

    val valoresError = Validaciones.medicion(valores).takeIf { valores.isNotBlank() }
    val precioError = Validaciones.precio(precio).takeIf { precio.isNotBlank() }
    val esValido = Validaciones.medicion(valores) == null && Validaciones.precio(precio) == null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar informe ${informe.codigo}") },
        text = {
            Column {
                OutlinedTextField(
                    value = valores,
                    onValueChange = { valores = it },
                    label = { Text("Valores de la medición *") },
                    minLines = 2,
                    isError = valoresError != null,
                    supportingText = {
                        valoresError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = observaciones,
                    onValueChange = { observaciones = it },
                    label = { Text("Observaciones") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = precio,
                    onValueChange = { nuevo ->
                        precio = nuevo.filter { it.isDigit() || it == '.' || it == ',' }
                    },
                    label = { Text("Valor del trabajo (opcional)") },
                    singleLine = true,
                    prefix = { Text("$ ") },
                    isError = precioError != null,
                    supportingText = {
                        precioError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(valores.trim(), observaciones.trim(), precio.trim()) },
                enabled = esValido
            ) { Text("Guardar y regenerar PDF") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

// ================= ELEMENTOS COMPARTIDOS =================

@Composable
private fun EstadoVacio(icono: ImageVector, titulo: String, mensaje: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DatoLinea(icon: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Distintivo visual del estado de aprobación.
@Composable
private fun EstadoChip(estado: String) {
    val (texto, fondo) = when (estado) {
        ESTADO_APROBADO -> "Aprobado" to MaterialTheme.colorScheme.primaryContainer
        ESTADO_RECHAZADO -> "Rechazado" to MaterialTheme.colorScheme.errorContainer
        else -> "Pendiente" to MaterialTheme.colorScheme.tertiaryContainer
    }
    Surface(color = fondo, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            color = Color.Unspecified,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
