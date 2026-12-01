package cl.duoc.aquanexo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.aquanexo.model.Resultado
import cl.duoc.aquanexo.ui.components.AppTopBar
import cl.duoc.aquanexo.ui.components.DialogoConfirmar
import cl.duoc.aquanexo.ui.components.SectionCard
import cl.duoc.aquanexo.ui.components.StepHeader
import cl.duoc.aquanexo.ui.components.color
import cl.duoc.aquanexo.util.Reglas
import cl.duoc.aquanexo.viewmodel.PreChequeoViewModel

@Composable
fun ResultadoScreen(
    id: Long,
    onVolver: () -> Unit,
    onConfirmado: () -> Unit,
    vm: PreChequeoViewModel = viewModel()
) {
    LaunchedEffect(id) { vm.cargar(id) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmando by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.consumirMensaje()
        }
    }

    val registro = state.registro

    Scaffold(
        topBar = { AppTopBar("Resultado preliminar", onVolver) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        if (registro == null) {
            Column(
                modifier = Modifier.padding(padding).fillMaxWidth().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.cargando) CircularProgressIndicator() else Text("Registro no encontrado")
            }
            return@Scaffold
        }

        val nivel = Reglas.nivelDe(registro)
        val resultado = Reglas.calcularResultado(state.items,nivel)
        val alertas = Reglas.alertas(state.items,nivel)
        val color = resultado.color()
        val bloqueo = Reglas.bloqueoAprobacion(state.items,registro)

        Column(
            modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StepHeader(
                step = "Paso 4 de 4",
                title = "Revisa antes de cerrar",
                description = "Revisa alertas y condiciones críticas antes de cerrar el registro."
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.10f)),
                border = BorderStroke(1.dp,color.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Surface(shape = CircleShape,color = color.copy(alpha = 0.14f)) {
                        Icon(
                            imageVector = when (resultado) {
                                Resultado.CUMPLE -> Icons.Default.CheckCircle
                                Resultado.OBSERVADO -> Icons.Default.Warning
                                Resultado.REQUIERE_REVISION -> Icons.Default.Error
                            },
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.padding(13.dp).size(32.dp)
                        )
                    }

                    Text(
                        resultado.etiqueta.uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = color
                    )
                    Text(
                        when (resultado) {
                            Resultado.CUMPLE -> "No se detectan alertas en los datos registrados."
                            Resultado.OBSERVADO -> "Existen observaciones que el supervisor debe considerar."
                            Resultado.REQUIERE_REVISION -> "Existe una condición crítica. Puedes guardar el borrador para mantener trazabilidad, pero la faena no puede cerrarse hasta corregirla."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SectionCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp),verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info,contentDescription = null,tint = MaterialTheme.colorScheme.primary)
                    Text("Hallazgos y alertas",style = MaterialTheme.typography.titleMedium,fontWeight = FontWeight.Bold)
                }

                if (alertas.isEmpty()) {
                    Text("Sin alertas: checklist completo y parámetros preventivos dentro de rangos de apoyo.",style = MaterialTheme.typography.bodyMedium)
                } else {
                    alertas.forEach { alerta ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•",color = color,fontWeight = FontWeight.Bold)
                            Text(alerta,style = MaterialTheme.typography.bodyMedium,modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            SectionCard {
                Text("Criterio de uso",style = MaterialTheme.typography.titleSmall,fontWeight = FontWeight.Bold)
                Text(
                    "AquaNexo permite conservar un borrador con hallazgos críticos, pero bloquea el cierre de la faena hasta corregir las condiciones exigidas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (bloqueo != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    border = BorderStroke(1.dp,MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                ) {
                    Column(Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("CIERRE BLOQUEADO · REQUIERE REVISIÓN",fontWeight = FontWeight.Black,color = MaterialTheme.colorScheme.error)
                        Text(bloqueo.replace("Bloqueo de seguridad:","Alerta de seguridad:"),color = MaterialTheme.colorScheme.onErrorContainer)
                        Text("Puedes guardar el borrador y retomarlo desde el historial; no quedará cerrado ni habilitado para post-chequeo.",style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Button(
                onClick = { confirmando = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (bloqueo == null) "Cerrar y guardar registro" else "Guardar borrador para corregir")
            }

            OutlinedButton(onClick = onVolver,modifier = Modifier.fillMaxWidth()) {
                Text("Volver a revisar")
            }
        }
    }

    if (confirmando) {
        val registroActual = state.registro
        val resultadoActual = if (registroActual != null) {
            Reglas.calcularResultado(state.items,Reglas.nivelDe(registroActual))
        } else {
            Resultado.OBSERVADO
        }

        DialogoConfirmar(
            titulo = if (resultadoActual == Resultado.REQUIERE_REVISION) "Guardar borrador" else "Cerrar pre-chequeo",
            texto = if (resultadoActual == Resultado.REQUIERE_REVISION) {
                "El borrador quedará como «${resultadoActual.etiqueta}». Podrás retomarlo desde el historial; el cierre seguirá bloqueado hasta corregir las condiciones críticas."
            } else {
                "El registro quedará guardado con resultado «${resultadoActual.etiqueta}»."
            },
            onConfirmar = {
                confirmando = false
                vm.confirmar(onConfirmado)
            },
            onCancelar = { confirmando = false }
        )
    }
}
