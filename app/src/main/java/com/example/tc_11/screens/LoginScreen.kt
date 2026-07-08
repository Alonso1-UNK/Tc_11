package com.example.tc_11.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tc_11.viewmodel.MascotasUiState

private val Ink = Color(0xFF16323A)
private val Muted = Color(0xFF64747B)
private val Canvas = Color(0xFFF5F8F7)
private val Teal = Color(0xFF00796B)
private val Coral = Color(0xFFE45C4F)
private val Green = Color(0xFF2E8B57)

@Composable
fun LoginScreen(
    uiState: MascotasUiState,
    onLogin: (correo: String, password: String) -> Unit,
    onRegister: (nombre: String, correo: String, password: String, rol: String) -> Unit,
    onDismissMessage: () -> Unit
) {
    var registro by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("Veterinario") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Canvas)
            .padding(22.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(8.dp),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Clinica Huellitas",
                    color = Ink,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (registro) {
                        "Crea una cuenta del personal"
                    } else {
                        "Ingresa con tu usuario de la veterinaria"
                    },
                    color = Muted,
                    fontSize = 14.sp
                )

                if (registro) {
                    LoginTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = "Nombre completo",
                        enabled = !uiState.autenticando
                    )
                    LoginTextField(
                        value = rol,
                        onValueChange = { rol = it },
                        label = "Rol",
                        enabled = !uiState.autenticando
                    )
                }

                LoginTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = "Correo",
                    enabled = !uiState.autenticando,
                    keyboardType = KeyboardType.Email
                )
                LoginTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Contrasena",
                    enabled = !uiState.autenticando,
                    keyboardType = KeyboardType.Password,
                    isPassword = true
                )

                if (uiState.error != null || uiState.aviso != null) {
                    MessageBanner(
                        message = uiState.error ?: uiState.aviso.orEmpty(),
                        isError = uiState.error != null,
                        onDismiss = onDismissMessage
                    )
                }

                Button(
                    onClick = {
                        if (registro) {
                            onRegister(nombre, correo, password, rol)
                        } else {
                            onLogin(correo, password)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !uiState.autenticando,
                    colors = ButtonDefaults.buttonColors(containerColor = Teal),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (uiState.autenticando) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = if (registro) "Crear cuenta" else "Iniciar sesion",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                OutlinedButton(
                    onClick = { registro = !registro },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.autenticando,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (registro) "Ya tengo cuenta" else "Crear usuario del personal",
                        color = Teal,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
