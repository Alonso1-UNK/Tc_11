package com.example.tc_11.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tc_11.data.EstadoClinico
import com.example.tc_11.data.Mascota
import com.example.tc_11.viewmodel.MascotasUiState

private val Ink = Color(0xFF16323A)
private val Muted = Color(0xFF64747B)
private val Canvas = Color(0xFFF5F8F7)
private val Teal = Color(0xFF00796B)
private val Coral = Color(0xFFE45C4F)

@Composable
fun AddPetScreen(
    uiState: MascotasUiState,
    pacienteInicial: Mascota?,
    onCancel: () -> Unit,
    onSave: (Mascota) -> Unit,
    onDismissError: () -> Unit,
    onSaved: () -> Unit
) {
    val editingKey = pacienteInicial?.id ?: "nuevo"
    var nombre by remember(editingKey) { mutableStateOf(pacienteInicial?.nombre.orEmpty()) }
    var especie by remember(editingKey) { mutableStateOf(pacienteInicial?.especie.orEmpty()) }
    var raza by remember(editingKey) { mutableStateOf(pacienteInicial?.raza.orEmpty()) }
    var edad by remember(editingKey) { mutableStateOf(pacienteInicial?.edad?.takeIf { it > 0 }?.toString().orEmpty()) }
    var sexo by remember(editingKey) { mutableStateOf(pacienteInicial?.sexo.orEmpty()) }
    var pesoKg by remember(editingKey) { mutableStateOf(pacienteInicial?.pesoKg?.takeIf { it > 0.0 }?.toString().orEmpty()) }
    var color by remember(editingKey) { mutableStateOf(pacienteInicial?.color.orEmpty()) }
    var tutorNombre by remember(editingKey) { mutableStateOf(pacienteInicial?.tutorNombre.orEmpty()) }
    var tutorTelefono by remember(editingKey) { mutableStateOf(pacienteInicial?.tutorTelefono.orEmpty()) }
    var tutorCorreo by remember(editingKey) { mutableStateOf(pacienteInicial?.tutorCorreo.orEmpty()) }
    var esterilizado by remember(editingKey) { mutableStateOf(pacienteInicial?.esterilizado ?: false) }
    var vacunasAlDia by remember(editingKey) { mutableStateOf(pacienteInicial?.vacunasAlDia ?: false) }
    var alergias by remember(editingKey) { mutableStateOf(pacienteInicial?.alergias.orEmpty()) }
    var medicamentos by remember(editingKey) { mutableStateOf(pacienteInicial?.medicamentos.orEmpty()) }
    var motivoConsulta by remember(editingKey) { mutableStateOf(pacienteInicial?.motivoConsulta.orEmpty()) }
    var diagnostico by remember(editingKey) { mutableStateOf(pacienteInicial?.diagnostico.orEmpty()) }
    var tratamiento by remember(editingKey) { mutableStateOf(pacienteInicial?.tratamiento.orEmpty()) }
    var estadoClinico by remember(editingKey) {
        mutableStateOf(pacienteInicial?.estadoClinico ?: EstadoClinico.ESTABLE.valor)
    }

    LaunchedEffect(uiState.cerrarFormulario) {
        if (uiState.cerrarFormulario) onSaved()
    }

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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (pacienteInicial == null) "Nuevo paciente" else "Editar ficha",
                            color = Ink,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Datos de consulta y seguimiento",
                            color = Muted,
                            fontSize = 13.sp
                        )
                    }
                    TextButton(onClick = onCancel, enabled = !uiState.guardando) {
                        Text("Cancelar", color = Teal, fontWeight = FontWeight.Bold)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionTitle("Paciente")
            AppTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = "Nombre de la mascota",
                enabled = !uiState.guardando
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTextField(
                    value = especie,
                    onValueChange = { especie = it },
                    label = "Especie",
                    placeholder = "Perro, gato...",
                    enabled = !uiState.guardando,
                    modifier = Modifier.weight(1f)
                )
                AppTextField(
                    value = raza,
                    onValueChange = { raza = it },
                    label = "Raza",
                    enabled = !uiState.guardando,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTextField(
                    value = edad,
                    onValueChange = { edad = it.filter(Char::isDigit) },
                    label = "Edad",
                    enabled = !uiState.guardando,
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(0.8f)
                )
                AppTextField(
                    value = pesoKg,
                    onValueChange = { value -> pesoKg = value.filter { it.isDigit() || it == '.' || it == ',' } },
                    label = "Peso kg",
                    enabled = !uiState.guardando,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                AppTextField(
                    value = sexo,
                    onValueChange = { sexo = it },
                    label = "Sexo",
                    enabled = !uiState.guardando,
                    modifier = Modifier.weight(1f)
                )
            }
            AppTextField(
                value = color,
                onValueChange = { color = it },
                label = "Color o senas",
                enabled = !uiState.guardando
            )

            SectionTitle("Tutor")
            AppTextField(
                value = tutorNombre,
                onValueChange = { tutorNombre = it },
                label = "Nombre del tutor",
                enabled = !uiState.guardando
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTextField(
                    value = tutorTelefono,
                    onValueChange = { tutorTelefono = it },
                    label = "Telefono",
                    enabled = !uiState.guardando,
                    keyboardType = KeyboardType.Phone,
                    modifier = Modifier.weight(1f)
                )
                AppTextField(
                    value = tutorCorreo,
                    onValueChange = { tutorCorreo = it },
                    label = "Correo",
                    enabled = !uiState.guardando,
                    keyboardType = KeyboardType.Email,
                    modifier = Modifier.weight(1f)
                )
            }

            SectionTitle("Estado clinico")
            StatusSelector(
                selected = estadoClinico,
                enabled = !uiState.guardando,
                onSelected = { estadoClinico = it }
            )
            ToggleRow(
                label = "Esterilizado",
                checked = esterilizado,
                enabled = !uiState.guardando,
                onCheckedChange = { esterilizado = it }
            )
            ToggleRow(
                label = "Vacunas al dia",
                checked = vacunasAlDia,
                enabled = !uiState.guardando,
                onCheckedChange = { vacunasAlDia = it }
            )

            SectionTitle("Consulta")
            AppTextField(
                value = motivoConsulta,
                onValueChange = { motivoConsulta = it },
                label = "Motivo de consulta",
                enabled = !uiState.guardando,
                minLines = 2
            )
            AppTextField(
                value = diagnostico,
                onValueChange = { diagnostico = it },
                label = "Diagnostico",
                enabled = !uiState.guardando,
                minLines = 2
            )
            AppTextField(
                value = tratamiento,
                onValueChange = { tratamiento = it },
                label = "Tratamiento",
                enabled = !uiState.guardando,
                minLines = 2
            )

            SectionTitle("Seguimiento")
            AppTextField(
                value = alergias,
                onValueChange = { alergias = it },
                label = "Alergias",
                placeholder = "Ninguna o detalle",
                enabled = !uiState.guardando
            )
            AppTextField(
                value = medicamentos,
                onValueChange = { medicamentos = it },
                label = "Medicamentos actuales",
                enabled = !uiState.guardando
            )

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    onSave(
                        Mascota(
                            id = pacienteInicial?.id.orEmpty(),
                            nombre = nombre,
                            especie = especie,
                            raza = raza,
                            edad = edad.toIntOrNull() ?: -1,
                            sexo = sexo,
                            pesoKg = parsePeso(pesoKg),
                            color = color,
                            tutorNombre = tutorNombre,
                            tutorTelefono = tutorTelefono,
                            tutorCorreo = tutorCorreo,
                            esterilizado = esterilizado,
                            vacunasAlDia = vacunasAlDia,
                            alergias = alergias,
                            medicamentos = medicamentos,
                            motivoConsulta = motivoConsulta,
                            diagnostico = diagnostico,
                            tratamiento = tratamiento,
                            proximaCita = pacienteInicial?.proximaCita.orEmpty(),
                            estadoClinico = estadoClinico,
                            fechaRegistro = pacienteInicial?.fechaRegistro.orEmpty()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !uiState.guardando,
                colors = ButtonDefaults.buttonColors(containerColor = Teal),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (uiState.guardando) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (pacienteInicial == null) "Guardar paciente" else "Actualizar ficha",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !uiState.guardando,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Volver", color = Teal, fontWeight = FontWeight.Bold)
            }
        }
    }

    uiState.error?.let { mensaje ->
        AlertDialog(
            onDismissRequest = onDismissError,
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text("Entendido", color = Teal, fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Text("Revisa la ficha", color = Coral, fontWeight = FontWeight.Bold)
            },
            text = { Text(mensaje) },
            containerColor = Color.White,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = Ink,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        modifier = Modifier.padding(top = 2.dp)
    )
}

@Composable
private fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = if (placeholder.isBlank()) null else ({ Text(placeholder) }),
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        minLines = minLines,
        singleLine = minLines == 1,
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal,
            focusedLabelColor = Teal,
            unfocusedBorderColor = Color(0xFFD5DEE0),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White.copy(alpha = 0.72f)
        )
    )
}

@Composable
private fun StatusSelector(
    selected: String,
    enabled: Boolean,
    onSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EstadoClinico.opciones.forEach { option ->
            val active = selected == option
            OutlinedButton(
                onClick = { onSelected(option) },
                enabled = enabled,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (active) Teal else Color.White,
                    contentColor = if (active) Color.White else Ink
                )
            ) {
                Text(
                    text = option,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Ink, fontWeight = FontWeight.SemiBold)
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled
            )
        }
    }
}

private fun parsePeso(value: String): Double {
    if (value.isBlank()) return 0.0
    return value.replace(',', '.').toDoubleOrNull() ?: -1.0
}
