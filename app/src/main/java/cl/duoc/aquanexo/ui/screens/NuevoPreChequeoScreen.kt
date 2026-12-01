package cl.duoc.aquanexo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.aquanexo.data.network.MarineClient
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.CloudOff
import cl.duoc.aquanexo.model.Usuario
import cl.duoc.aquanexo.ui.components.AppTopBar
import cl.duoc.aquanexo.ui.components.ocultarTecladoAlTocarFondo
import cl.duoc.aquanexo.ui.components.InfoPill
import cl.duoc.aquanexo.ui.components.SectionCard
import cl.duoc.aquanexo.ui.components.Selector
import cl.duoc.aquanexo.ui.components.StepHeader
import cl.duoc.aquanexo.util.DatosDemo
import cl.duoc.aquanexo.util.Reglas
import cl.duoc.aquanexo.viewmodel.PreChequeoViewModel

@Composable
fun NuevoPreChequeoScreen(
    usuario: Usuario,
    onVolver: () -> Unit,
    onCreado: (Long) -> Unit,
    vm: PreChequeoViewModel = viewModel()
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    var centro by rememberSaveable { mutableStateOf(DatosDemo.centros.first()) }
    var buzo by rememberSaveable { mutableStateOf(DatosDemo.buzos.first()) }
    var buzoEmergencia by rememberSaveable { mutableStateOf(DatosDemo.buzos.getOrElse(1) { DatosDemo.buzos.first() }) }
    var profundidadRango by rememberSaveable { mutableStateOf(DatosDemo.profundidades.first()) }
    var estadoPuerto by rememberSaveable { mutableStateOf(DatosDemo.estadosPuerto.first()) }
    var marTexto by remember { mutableStateOf("Selecciona un centro para consultar condiciones marinas") }
    var marDisponible by remember { mutableStateOf(false) }
    val perfilBuzo = DatosDemo.buzo(buzo)
    val perfilEmergencia = DatosDemo.buzo(buzoEmergencia)

    val fechaActual = remember { Reglas.fechaHoy() }
    val horaActual = remember { Reglas.horaAhora() }

    LaunchedEffect(centro) {
        if (centro.isBlank()) return@LaunchedEffect
        val coordenadas = when {
            "Calbuco" in centro -> -41.77 to -73.13
            "Hornopirén" in centro -> -41.97 to -72.47
            else -> -43.12 to -73.62
        }
        runCatching { MarineClient.api.current(coordenadas.first, coordenadas.second).current }
            .onSuccess { actual ->
                marDisponible = actual != null
                marTexto = if (actual != null) "Oleaje ${actual.wave_height ?: 0.0} m · Temperatura mar ${actual.sea_surface_temperature ?: 0.0} °C" else "Sin datos marinos disponibles"
            }.onFailure { marDisponible = false; marTexto = "Sin conexión a API marina · el pre-chequeo continúa offline" }
    }

    Scaffold(
        modifier = Modifier.ocultarTecladoAlTocarFondo(),
        topBar = { AppTopBar("Nuevo pre-chequeo", onVolver) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StepHeader(
                step = "Paso 1 de 4",
                title = "Identifica la faena",
                description = "Selecciona centro y buzo. La fecha, hora y supervisor quedan trazados automáticamente."
            )

            SectionCard {
                Selector(
                    etiqueta = "Centro de operación",
                    opciones = DatosDemo.centros,
                    seleccion = centro,
                    onSeleccion = { centro = it },
                    error = state.errores["centro"],
                    icono = Icons.Default.Place
                )

                Selector(
                    etiqueta = "Buzo (ficticio)",
                    opciones = DatosDemo.buzos,
                    seleccion = buzo,
                    onSeleccion = { buzo = it },
                    error = state.errores["buzo"],
                    icono = Icons.Default.Person
                )

                OutlinedTextField(
                    value = usuario.nombre,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Supervisor responsable") },
                    leadingIcon = {
                        Icon(Icons.Default.Security, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SectionCard {
                Text("Condiciones operacionales", style = MaterialTheme.typography.titleMedium)

                Selector(
                    etiqueta = "Profundidad planificada",
                    opciones = DatosDemo.profundidades,
                    seleccion = profundidadRango,
                    onSeleccion = { profundidadRango = it },
                    error = state.errores["profundidad"],
                    icono = Icons.Default.Waves
                )

                Selector(
                    etiqueta = "Buzo de emergencia (ficticio)",
                    opciones = DatosDemo.buzos,
                    seleccion = buzoEmergencia,
                    onSeleccion = { buzoEmergencia = it },
                    error = state.errores["buzoEmergencia"],
                    icono = Icons.Default.Security
                )

                Selector(
                    etiqueta = "Estado Capitanía de Puerto (simulado)",
                    opciones = DatosDemo.estadosPuerto,
                    seleccion = estadoPuerto,
                    onSeleccion = { estadoPuerto = it },
                    error = state.errores["puerto"],
                    icono = Icons.Default.Place
                )

                Text(
                    "El estado de puerto queda registrado como referencia. Las advertencias no impiden crear el pre-chequeo y pueden revisarse después.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(if (marDisponible) Icons.Default.Waves else Icons.Default.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("Condiciones marinas externas", style = MaterialTheme.typography.titleMedium)
                        Text(marTexto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Fuente demo: Open-Meteo Marine API", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            perfilBuzo?.let { perfil ->
                SectionCard {
                    Text("Ficha ficticia del buzo principal", style = MaterialTheme.typography.titleMedium)
                    Text("${perfil.edad} años · ${perfil.gradoEscuela ?: "SIN grado registrado"}")
                    Text("Habilitación: ${if (perfil.habilitado) "Habilitado" else "NO habilitado"} · Test esfuerzo: ${if (perfil.testEsfuerzoVigente) "vigente" else "NO vigente"}")
                    Text("Centros asociados: ${perfil.centrosAsociados.joinToString()}", style = MaterialTheme.typography.bodySmall)
                    Text("Carpeta documental: ${perfil.documentos.joinToString()}", style = MaterialTheme.typography.bodySmall)
                    DatosDemo.motivoBloqueoBuzo(perfil)?.let { motivo ->
                        Text("Advertencia: $motivo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                    Text("El historial único puede consultarse en Historial buscando este buzo y filtrando por centro.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            perfilEmergencia?.let { perfil ->
                SectionCard {
                    Text("Validación del buzo de emergencia", style = MaterialTheme.typography.titleMedium)
                    Text("${perfil.gradoEscuela ?: "SIN grado registrado"} · ${if (perfil.habilitado) "Habilitado" else "NO habilitado"}")
                    DatosDemo.motivoBloqueoBuzo(perfil)?.let { motivo ->
                        Text("Advertencia: $motivo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }

            SectionCard {
                Text(
                    "Trazabilidad automática",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoPill(
                        icon = Icons.Default.Schedule,
                        text = fechaActual,
                        modifier = Modifier.weight(1f)
                    )
                    InfoPill(
                        icon = Icons.Default.Schedule,
                        text = horaActual,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    "Estos valores se vuelven a generar en el ViewModel al guardar el registro, evitando modificaciones manuales.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = {
                    vm.crear(
                        centro = centro,
                        fecha = fechaActual,
                        hora = horaActual,
                        buzo = buzo,
                        supervisor = usuario.nombre,
                        profundidadRango = profundidadRango,
                        buzoEmergencia = buzoEmergencia,
                        estadoPuerto = estadoPuerto,
                        buzoEdad = perfilBuzo?.edad ?: 30,
                        testEsfuerzoVigente = perfilBuzo?.testEsfuerzoVigente ?: true,
                        onCreado = onCreado
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear y comenzar checklist")
            }
        }
    }
}
