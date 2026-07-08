package com.example.tc_11

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tc_11.data.Mascota
import com.example.tc_11.notifications.AppointmentNotificationScheduler
import com.example.tc_11.screens.AddPetScreen
import com.example.tc_11.screens.HomeScreen
import com.example.tc_11.screens.LoginScreen
import com.example.tc_11.screens.PetDetailScreen
import com.example.tc_11.ui.theme.Tc_11Theme
import com.example.tc_11.viewmodel.MascotasViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Tc_11Theme {
                MascotasApp()
            }
        }
    }
}

@Composable
private fun MascotasApp(
    viewModel: MascotasViewModel = viewModel()
) {
    var pantalla by rememberSaveable { mutableStateOf(AppScreen.HOME.name) }
    var pacienteSeleccionadoId by rememberSaveable { mutableStateOf<String?>(null) }
    var pacienteEnEdicionId by rememberSaveable { mutableStateOf<String?>(null) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appointmentScheduler = remember(context) {
        AppointmentNotificationScheduler(context.applicationContext)
    }

    NotificationPermissionEffect(enabled = uiState.autenticado)

    LaunchedEffect(uiState.autenticado, uiState.citas) {
        if (uiState.autenticado) {
            appointmentScheduler.scheduleAll(uiState.citas)
        }
    }

    if (!uiState.autenticado) {
        LoginScreen(
            uiState = uiState,
            onLogin = viewModel::iniciarSesion,
            onRegister = viewModel::registrarUsuario,
            onDismissMessage = {
                viewModel.limpiarError()
                viewModel.consumirAviso()
            }
        )
        return
    }

    when (pantalla) {
        AppScreen.FORM.name -> {
            val pacienteEnEdicion = uiState.mascotas.firstOrNull { it.id == pacienteEnEdicionId }
            AddPetScreen(
                uiState = uiState,
                pacienteInicial = pacienteEnEdicion,
                onCancel = {
                    viewModel.limpiarError()
                    viewModel.consumirFormularioCompletado()
                    pacienteEnEdicionId = null
                    pantalla = AppScreen.HOME.name
                },
                onSave = { paciente ->
                    if (paciente.id.isBlank()) {
                        viewModel.registrarMascota(paciente)
                    } else {
                        viewModel.actualizarMascota(paciente)
                    }
                },
                onDismissError = viewModel::limpiarError,
                onSaved = {
                    viewModel.consumirFormularioCompletado()
                    pacienteEnEdicionId = null
                    pantalla = AppScreen.HOME.name
                }
            )
        }

        AppScreen.DETAIL.name -> {
            val paciente = uiState.mascotas.firstOrNull { it.id == pacienteSeleccionadoId }
            if (paciente == null) {
                pantalla = AppScreen.HOME.name
            } else {
                PetDetailScreen(
                    mascota = paciente,
                    uiState = uiState,
                    citas = uiState.citasDeMascota(paciente.id),
                    onBack = {
                        pacienteSeleccionadoId = null
                        pantalla = AppScreen.HOME.name
                    },
                    onEdit = {
                        pacienteEnEdicionId = paciente.id
                        pantalla = AppScreen.FORM.name
                    },
                    onDelete = {
                        viewModel.eliminarMascota(paciente.id)
                        pacienteSeleccionadoId = null
                        pantalla = AppScreen.HOME.name
                    },
                    onScheduleAppointment = { fechaHora, motivo, responsable, notas ->
                        viewModel.registrarCita(
                            mascota = paciente,
                            fechaHora = fechaHora,
                            motivo = motivo,
                            responsable = responsable,
                            notas = notas,
                            onCitaAgendada = appointmentScheduler::schedule
                        )
                    },
                    onDeleteAppointment = { citaId ->
                        viewModel.eliminarCita(
                            id = citaId,
                            onCitaEliminada = appointmentScheduler::cancel
                        )
                    },
                    onDismissError = viewModel::limpiarError
                )
            }
        }

        else -> {
            HomeScreen(
                uiState = uiState,
                onSearchChange = viewModel::actualizarBusqueda,
                onFilterChange = viewModel::actualizarFiltro,
                onRetry = viewModel::cargarMascotas,
                onLogout = {
                    pacienteSeleccionadoId = null
                    pacienteEnEdicionId = null
                    pantalla = AppScreen.HOME.name
                    viewModel.cerrarSesion()
                },
                onAddClick = {
                    viewModel.limpiarError()
                    pacienteEnEdicionId = null
                    pantalla = AppScreen.FORM.name
                },
                onMascotaClick = { paciente ->
                    pacienteSeleccionadoId = paciente.id
                    pantalla = AppScreen.DETAIL.name
                },
                onDismissMessage = {
                    viewModel.limpiarError()
                    viewModel.consumirAviso()
                }
            )
        }
    }
}

private enum class AppScreen {
    HOME,
    FORM,
    DETAIL
}

@SuppressLint("InlinedApi")
@Composable
private fun NotificationPermissionEffect(enabled: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    var permissionRequested by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { permissionRequested = true }
    )

    LaunchedEffect(enabled) {
        val alreadyGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (enabled && !permissionRequested && !alreadyGranted) {
            permissionRequested = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
