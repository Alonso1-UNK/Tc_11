package com.example.tc_11.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tc_11.data.Cita
import com.example.tc_11.data.EstadoCita
import com.example.tc_11.data.EstadoClinico
import com.example.tc_11.data.Mascota
import com.example.tc_11.viewmodel.MascotasUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val Ink = Color(0xFF16323A)
private val Muted = Color(0xFF64747B)
private val Canvas = Color(0xFFF5F8F7)
private val Teal = Color(0xFF00796B)
private val Blue = Color(0xFF2D6CDF)
private val Amber = Color(0xFFFFA726)
private val Coral = Color(0xFFE45C4F)
private val Green = Color(0xFF2E8B57)

@Composable
fun PetDetailScreen(
    mascota: Mascota,
    uiState: MascotasUiState,
    citas: List<Cita>,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onScheduleAppointment: (fechaHora: String, motivo: String, responsable: String, notas: String) -> Unit,
    onDeleteAppointment: (String) -> Unit,
    onDismissError: () -> Unit
) {
    var confirmDelete by remember { mutableStateOf(false) }
    var showAppointmentDialog by remember { mutableStateOf(false) }
    val deleting = uiState.eliminandoId == mascota.id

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
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onBack) {
                        Text("Volver", color = Teal, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Ficha clinica",
                        color = Ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    TextButton(onClick = onEdit, enabled = !deleting) {
                        Text("Editar", color = Teal, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Header(
                mascota = mascota,
                proximaCita = citas.firstOrNull { it.estado == EstadoCita.PROGRAMADA.valor }?.fechaHora.orEmpty()
            )

            DetailSection(title = "Tutor") {
                InfoLine("Nombre", mascota.tutorNombre.ifBlank { "Sin registrar" })
                InfoLine("Telefono", mascota.tutorTelefono.ifBlank { "Sin registrar" })
                InfoLine("Correo", mascota.tutorCorreo.ifBlank { "Sin registrar" })
            }

            DetailSection(title = "Datos del paciente") {
                InfoLine("Especie", mascota.especie.ifBlank { "Sin registrar" })
                InfoLine("Raza", mascota.raza.ifBlank { "Sin registrar" })
                InfoLine("Edad", mascota.edadDescripcion)
                InfoLine("Peso", mascota.pesoDescripcion)
                InfoLine("Sexo", mascota.sexo.ifBlank { "Sin registrar" })
                InfoLine("Color o senas", mascota.color.ifBlank { "Sin registrar" })
                InfoLine("Esterilizado", if (mascota.esterilizado) "Si" else "No")
                InfoLine("Vacunas", if (mascota.vacunasAlDia) "Al dia" else "Pendientes")
            }

            DetailSection(title = "Consulta actual") {
                LongInfo("Motivo", mascota.motivoConsulta)
                LongInfo("Diagnostico", mascota.diagnostico.ifBlank { "Pendiente" })
                LongInfo("Tratamiento", mascota.tratamiento.ifBlank { "Pendiente" })
            }

            DetailSection(title = "Seguimiento") {
                LongInfo("Alergias", mascota.alergias.ifBlank { "Ninguna registrada" })
                LongInfo("Medicamentos", mascota.medicamentos.ifBlank { "Ninguno registrado" })
                InfoLine("Creado", mascota.fechaRegistro.ifBlank { "Sin fecha" })
            }

            DetailSection(title = "Agenda") {
                if (citas.isEmpty()) {
                    Text(
                        text = "Sin citas programadas.",
                        color = Muted,
                        fontSize = 14.sp
                    )
                } else {
                    citas.forEach { cita ->
                        AppointmentItem(
                            cita = cita,
                            deleting = uiState.eliminandoCitaId == cita.id,
                            onDelete = { onDeleteAppointment(cita.id) }
                        )
                    }
                }
                Button(
                    onClick = { showAppointmentDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.guardandoCita,
                    colors = ButtonDefaults.buttonColors(containerColor = Teal),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Agendar cita", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = { confirmDelete = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !deleting,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Coral)
            ) {
                if (deleting) {
                    CircularProgressIndicator(color = Coral, strokeWidth = 2.dp)
                } else {
                    Text("Eliminar paciente", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Coral),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancelar", color = Teal, fontWeight = FontWeight.Bold)
                }
            },
            title = { Text("Eliminar paciente", color = Ink, fontWeight = FontWeight.Bold) },
            text = { Text("Esta accion eliminara la ficha de ${mascota.nombre} de la veterinaria.") },
            containerColor = Color.White,
            shape = RoundedCornerShape(8.dp)
        )
    }

    if (showAppointmentDialog) {
        AppointmentDialog(
            mascota = mascota,
            saving = uiState.guardandoCita,
            onDismiss = { showAppointmentDialog = false },
            onSave = { fechaHora, motivo, responsable, notas ->
                onScheduleAppointment(fechaHora, motivo, responsable, notas)
                showAppointmentDialog = false
            }
        )
    }

    uiState.error?.let { mensaje ->
        AlertDialog(
            onDismissRequest = onDismissError,
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text("Entendido", color = Teal, fontWeight = FontWeight.Bold)
                }
            },
            title = { Text("Operacion no completada", color = Coral, fontWeight = FontWeight.Bold) },
            text = { Text(mensaje) },
            containerColor = Color.White,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
private fun AppointmentItem(
    cita: Cita,
    deleting: Boolean,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (cita.estado == EstadoCita.PROGRAMADA.valor) Teal.copy(alpha = 0.08f) else Color(0xFFF3F5F5),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(cita.fechaHora, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(cita.motivo, color = Muted, fontSize = 13.sp)
                    if (cita.responsable.isNotBlank()) {
                        Text("Responsable: ${cita.responsable}", color = Muted, fontSize = 12.sp)
                    }
                    if (cita.notas.isNotBlank()) {
                        Text(cita.notas, color = Muted, fontSize = 12.sp)
                    }
                }
                TextButton(onClick = onDelete, enabled = !deleting) {
                    if (deleting) {
                        CircularProgressIndicator(color = Coral, strokeWidth = 2.dp)
                    } else {
                        Text("Quitar", color = Coral, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppointmentDialog(
    mascota: Mascota,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (fechaHora: String, motivo: String, responsable: String, notas: String) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var selectedHour by remember { mutableStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableStateOf(0) }
    var motivo by remember { mutableStateOf("") }
    var responsable by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }

    val fechaHora = selectedDateMillis?.let { millis ->
        formatDateTime(millis, selectedHour, selectedMinute)
    }.orEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { onSave(fechaHora, motivo, responsable, notas) },
                enabled = !saving && fechaHora.isNotBlank() && motivo.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Teal),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text("Cancelar", color = Teal, fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Text(
                text = "Agendar cita",
                color = Ink,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = mascota.nombre,
                    color = Muted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = selectedDateMillis?.let { formatDate(it) } ?: "Fecha",
                            color = Teal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(formatTime(selectedHour, selectedMinute), color = Teal)
                    }
                }
                AppointmentTextField(
                    value = motivo,
                    onValueChange = { motivo = it },
                    label = "Motivo"
                )
                AppointmentTextField(
                    value = responsable,
                    onValueChange = { responsable = it },
                    label = "Responsable"
                )
                AppointmentTextField(
                    value = notas,
                    onValueChange = { notas = it },
                    label = "Notas",
                    minLines = 2
                )
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(8.dp)
    )

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDateMillis = dateState.selectedDateMillis
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar", color = Teal, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar", color = Teal)
                }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedHour = timeState.hour
                        selectedMinute = timeState.minute
                        showTimePicker = false
                    }
                ) {
                    Text("Aceptar", color = Teal, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancelar", color = Teal)
                }
            },
            title = { Text("Hora de la cita", color = Ink, fontWeight = FontWeight.Bold) },
            text = { TimePicker(state = timeState) },
            containerColor = Color.White,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
private fun AppointmentTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        minLines = minLines,
        singleLine = minLines == 1,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal,
            focusedLabelColor = Teal,
            unfocusedBorderColor = Color(0xFFD5DEE0),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}

@Composable
private fun Header(
    mascota: Mascota,
    proximaCita: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(statusColor(mascota.estadoClinico).copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mascota.nombre.firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                        color = statusColor(mascota.estadoClinico),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mascota.nombre,
                        color = Ink,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${mascota.especie} | ${mascota.raza}",
                        color = Muted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(mascota.estadoClinico, statusColor(mascota.estadoClinico))
                Pill(if (mascota.vacunasAlDia) "Vacunas al dia" else "Vacunas pendientes", Blue)
                if (proximaCita.isNotBlank()) {
                    Pill("Cita $proximaCita", Amber)
                }
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(label, color = Muted, fontSize = 13.sp, modifier = Modifier.weight(0.8f))
        Text(
            text = value,
            color = Ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1.2f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LongInfo(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Muted, fontSize = 13.sp)
        Text(
            text = value.ifBlank { "Sin registrar" },
            color = Ink,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun Pill(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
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

private fun formatDateTime(dateMillis: Long, hour: Int, minute: Int): String {
    val selectedDate = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = dateMillis
    }
    val calendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, selectedDate.get(Calendar.YEAR))
        set(Calendar.MONTH, selectedDate.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, selectedDate.get(Calendar.DAY_OF_MONTH))
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(calendar.time)
}

private fun formatDate(dateMillis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(dateMillis))
}

private fun formatTime(hour: Int, minute: Int): String {
    return "%02d:%02d".format(hour, minute)
}
