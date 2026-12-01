package cl.duoc.aquanexo.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.aquanexo.model.EstadoItem
import cl.duoc.aquanexo.ui.components.AppTopBar
import cl.duoc.aquanexo.ui.components.InfoPill
import cl.duoc.aquanexo.ui.components.ItemCard
import cl.duoc.aquanexo.ui.components.ocultarTecladoAlTocarFondo
import cl.duoc.aquanexo.ui.components.StepHeader
import cl.duoc.aquanexo.ui.theme.Ambar
import cl.duoc.aquanexo.ui.theme.BordeMar
import cl.duoc.aquanexo.ui.theme.Rojo
import cl.duoc.aquanexo.ui.theme.Verde
import cl.duoc.aquanexo.util.Almacenamiento
import cl.duoc.aquanexo.util.Reglas
import cl.duoc.aquanexo.viewmodel.PreChequeoViewModel
import java.io.File

@Composable
fun ChecklistScreen(
    id: Long,
    onVolver: () -> Unit,
    onContinuar: () -> Unit,
    vm: PreChequeoViewModel = viewModel()
) {
    LaunchedEffect(id) { vm.cargar(id) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.consumirMensaje()
        }
    }

    var itemActivo by rememberSaveable { mutableStateOf<Long?>(null) }
    var rutaCamara by rememberSaveable { mutableStateOf<String?>(null) }

    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { tomada ->
        val item = itemActivo
        val ruta = rutaCamara
        if (tomada && item != null && ruta != null) vm.guardarFoto(item, Almacenamiento.comoTexto(File(ruta)))
    }

    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        val item = itemActivo
        if (uri != null && item != null) vm.importarFoto(item, uri)
    }

    fun abrirCamara(itemId: Long) {
        itemActivo = itemId
        val archivo = Almacenamiento.nuevoArchivo(context)
        rutaCamara = archivo.absolutePath
        val uri = FileProvider.getUriForFile(context,"${context.packageName}.fileprovider",archivo)
        try { camara.launch(uri) } catch (_: Exception) { vm.mostrarMensaje("No se encontró una cámara. Usa la galería.") }
    }

    fun abrirGaleria(itemId: Long) {
        itemActivo = itemId
        galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    val evaluados = state.items.count { it.estado != EstadoItem.PENDIENTE }
    val total = state.items.size
    val observados = state.items.count { it.estado == EstadoItem.OBSERVADO }
    val noCumple = state.items.count { it.estado == EstadoItem.NO_CUMPLE }
    val progreso = if (total == 0) 0f else evaluados / total.toFloat()

    Scaffold(
        modifier = Modifier.ocultarTecladoAlTocarFondo(),
        topBar = { AppTopBar("Checklist de seguridad", onVolver) },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            Surface(tonalElevation = 5.dp,color = MaterialTheme.colorScheme.surface,border = BorderStroke(1.dp,BordeMar)) {
                Column(
                    modifier = Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(),verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Progreso del checklist",style = MaterialTheme.typography.labelLarge,fontWeight = FontWeight.Bold)
                            Text("$evaluados de $total ítems · ${(progreso * 100).toInt()}%",style = MaterialTheme.typography.bodySmall,color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (noCumple > 0) InfoPill(Icons.Default.Warning,"$noCumple no cumple",tint = Rojo)
                        else if (observados > 0) InfoPill(Icons.Default.Warning,"$observados observados",tint = Ambar)
                        else InfoPill(Icons.Default.CheckCircle,"Sin alertas",tint = Verde)
                    }

                    LinearProgressIndicator(progress = { progreso },modifier = Modifier.fillMaxWidth(),color = Verde,trackColor = Verde.copy(alpha = 0.13f))

                    Button(onClick = { vm.validarChecklist(onContinuar) },modifier = Modifier.fillMaxWidth()) {
                        Text("Continuar · Salud del buzo")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).imePadding(),
            contentPadding = PaddingValues(start = 16.dp,end = 16.dp,top = 16.dp,bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                StepHeader(
                    step = "Paso 2 de 4",
                    title = "Verifica condiciones críticas",
                    description = "Evalúa cada elemento, registra hallazgos y adjunta evidencia cuando corresponda."
                )
            }

            if (Reglas.profundidadSobre20(state.registro?.profundidadRango.orEmpty())) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Text(
                            "Profundidad ${state.registro?.profundidadRango}: se recomienda adjuntar fotografía de la maleta/equipo. Puedes continuar y completar la evidencia después.",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            state.items.groupBy { it.categoria }.forEach { (categoria, lista) ->
                item(key = categoria) {
                    CategoriaChecklist(categoria,lista.count { it.estado != EstadoItem.PENDIENTE },lista.size)
                }
                items(lista,key = { it.id }) { elemento ->
                    ItemCard(
                        item = elemento,
                        onEstado = { vm.cambiarEstado(elemento.id,it) },
                        onObservacion = { vm.cambiarObservacion(elemento.id,it) },
                        onCamara = { abrirCamara(elemento.id) },
                        onGaleria = { abrirGaleria(elemento.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoriaChecklist(categoria: String,completados: Int,total: Int) {
    val icono: ImageVector = when {
        "Equipamiento" in categoria -> Icons.Default.Security
        "Compresor" in categoria -> Icons.Default.Build
        "Emergencia" in categoria -> Icons.Default.Warning
        else -> Icons.Default.Waves
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp,MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp,vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icono,contentDescription = null,tint = MaterialTheme.colorScheme.primary)
            Text(categoria,style = MaterialTheme.typography.titleSmall,modifier = Modifier.weight(1f),fontWeight = FontWeight.Bold)
            Text("$completados/$total",style = MaterialTheme.typography.labelLarge,color = MaterialTheme.colorScheme.primary)
        }
    }
}
