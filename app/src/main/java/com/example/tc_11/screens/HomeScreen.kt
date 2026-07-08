package com.example.tc_11.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tc_11.data.EstadoClinico
import com.example.tc_11.data.Mascota
import com.example.tc_11.viewmodel.FiltroPacientes
import com.example.tc_11.viewmodel.MascotasUiState

private val Ink = Color(0xFF16323A)
private val Muted = Color(0xFF64747B)
private val Canvas = Color(0xFFF5F8F7)
private val Teal = Color(0xFF00796B)
private val Blue = Color(0xFF2D6CDF)
private val Amber = Color(0xFFFFA726)
private val Coral = Color(0xFFE45C4F)
private val Green = Color(0xFF2E8B57)

@Composable
fun HomeScreen(
    uiState: MascotasUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    onAddClick: () -> Unit,
    onMascotaClick: (Mascota) -> Unit,
    onDismissMessage: () -> Unit
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Canvas),
        containerColor = Canvas,
        topBar = {
            Surface(color = Color.White, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Clinica Huellitas",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = uiState.usuarioActual?.let { "${it.rol}: ${it.nombre}" }
                                ?: "Pacientes, citas e historia clinica",
                            color = Muted,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DashboardSummary(uiState = uiState)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onLogout,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cerrar sesion", color = Teal)
                    }
                    Button(
                        onClick = onAddClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Registrar paciente")
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.busqueda,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Buscar por paciente, tutor, telefono o diagnostico") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Teal,
                        unfocusedBorderColor = Color(0xFFD5DEE0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }

            item {
                FilterRow(
                    selected = uiState.filtro,
                    onFilterChange = onFilterChange
                )
            }

            if (uiState.error != null || uiState.aviso != null) {
                item {
                    MessageBanner(
                        message = uiState.error ?: uiState.aviso.orEmpty(),
                        isError = uiState.error != null,
                        onDismiss = onDismissMessage
                    )
                }
            }

            when {
                uiState.cargando -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Teal)
                        }
                    }
                }

                uiState.mascotasFiltradas.isEmpty() -> {
                    item {
                        EmptyState(
                            hasSearch = uiState.busqueda.isNotBlank() || uiState.filtro != FiltroPacientes.TODOS.valor,
                            onRetry = onRetry
                        )
                    }
                }

                else -> {
                    items(
                        items = uiState.mascotasFiltradas,
                        key = { mascota -> mascota.id.ifBlank { "${mascota.nombre}-${mascota.raza}-${mascota.tutorTelefono}" } }
                    ) { mascota ->
                        PatientCard(
                            mascota = mascota,
                            proximaCita = uiState.proximaCitaDeMascota(mascota.id),
                            onClick = { onMascotaClick(mascota) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardSummary(uiState: MascotasUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile(
                title = "Pacientes",
                value = uiState.totalPacientes.toString(),
                color = Teal,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                title = "Citas",
                value = uiState.citasProgramadas.toString(),
                color = Amber,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile(
                title = "Urgentes",
                value = uiState.pacientesUrgentes.toString(),
                color = Coral,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                title = "Vacunas al dia",
                value = uiState.mascotas.count { it.vacunasAlDia }.toString(),
                color = Blue,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(86.dp),
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Muted,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text("Hoy", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun FilterRow(
    selected: String,
    onFilterChange: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        FiltroPacientes.opciones.forEach { option ->
            val active = option == selected
            val container = if (active) Teal else Color.White
            val content = if (active) Color.White else Ink
            OutlinedButton(
                onClick = { onFilterChange(option) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = container,
                    contentColor = content
                )
            ) {
                Text(
                    text = option,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MessageBanner(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {
    val color = if (isError) Coral else Green
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = color, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EmptyState(
    hasSearch: Boolean,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (hasSearch) "No hay pacientes con ese filtro" else "Aun no hay pacientes",
                color = Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (hasSearch) {
                    "Prueba con otro nombre, tutor, estado o cita."
                } else {
                    "Registra el primer paciente para iniciar la historia clinica."
                },
                color = Muted,
                fontSize = 14.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Recargar", color = Teal)
                }
            }
        }
    }
}

@Composable
private fun PatientCard(
    mascota: Mascota,
    proximaCita: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(statusColor(mascota.estadoClinico).copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mascota.nombre.firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                        color = statusColor(mascota.estadoClinico),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mascota.nombre,
                        color = Ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${mascota.especie} | ${mascota.raza} | ${mascota.edadDescripcion}",
                        color = Muted,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(mascota.estadoClinico)
            }

            Text(
                text = "Tutor: ${mascota.tutorNombre.ifBlank { "Sin tutor" }} | ${mascota.tutorTelefono.ifBlank { "Sin telefono" }}",
                color = Ink,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (mascota.motivoConsulta.isNotBlank()) {
                Text(
                    text = "Consulta: ${mascota.motivoConsulta}",
                    color = Muted,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChip(text = if (mascota.vacunasAlDia) "Vacunas al dia" else "Vacunas pendientes", color = Blue)
                if (proximaCita.isNotBlank()) {
                    InfoChip(text = proximaCita, color = Amber)
                }
            }
        }
    }
}

@Composable
private fun StatusPill(status: String) {
    val color = statusColor(status)
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun InfoChip(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun statusColor(status: String): Color {
    return when (status) {
        EstadoClinico.URGENTE.valor -> Coral
        EstadoClinico.OBSERVACION.valor -> Amber
        else -> Green
    }
}
