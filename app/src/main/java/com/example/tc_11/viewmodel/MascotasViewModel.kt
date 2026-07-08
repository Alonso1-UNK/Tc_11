package com.example.tc_11.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tc_11.data.Cita
import com.example.tc_11.data.EstadoClinico
import com.example.tc_11.data.EstadoCita
import com.example.tc_11.data.Mascota
import com.example.tc_11.data.Usuario
import com.example.tc_11.data.repository.AuthRepository
import com.example.tc_11.data.repository.CitasRepository
import com.example.tc_11.data.repository.MascotasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MascotasUiState(
    val usuarioActual: Usuario? = null,
    val mascotas: List<Mascota> = emptyList(),
    val citas: List<Cita> = emptyList(),
    val busqueda: String = "",
    val filtro: String = FiltroPacientes.TODOS.valor,
    val autenticando: Boolean = false,
    val cargando: Boolean = false,
    val cargandoCitas: Boolean = false,
    val guardando: Boolean = false,
    val guardandoCita: Boolean = false,
    val eliminandoId: String? = null,
    val eliminandoCitaId: String? = null,
    val error: String? = null,
    val aviso: String? = null,
    val cerrarFormulario: Boolean = false
) {
    val autenticado: Boolean
        get() = usuarioActual != null

    val totalPacientes: Int
        get() = mascotas.size

    val pacientesUrgentes: Int
        get() = mascotas.count { it.estadoClinico == EstadoClinico.URGENTE.valor }

    val citasProgramadas: Int
        get() = citas.count { it.estado == EstadoCita.PROGRAMADA.valor }

    val mascotasFiltradas: List<Mascota>
        get() = mascotas
            .filter { mascota -> mascota.coincideConBusqueda(busqueda) }
            .filter { mascota ->
                when (filtro) {
                    FiltroPacientes.URGENTES.valor -> mascota.estadoClinico == EstadoClinico.URGENTE.valor
                    FiltroPacientes.OBSERVACION.valor -> mascota.estadoClinico == EstadoClinico.OBSERVACION.valor
                    FiltroPacientes.CITAS.valor -> citas.any { cita ->
                            cita.idmascota == mascota.id && cita.estado == EstadoCita.PROGRAMADA.valor
                        }
                    else -> true
                }
            }

    fun citasDeMascota(idmascota: String): List<Cita> {
        return citas
            .filter { it.idmascota == idmascota }
            .sortedBy { it.fechaHora }
    }

    fun proximaCitaDeMascota(idmascota: String): String {
        return citasDeMascota(idmascota)
            .firstOrNull { it.estado == EstadoCita.PROGRAMADA.valor }
            ?.fechaHora
            .orEmpty()
    }
}

enum class FiltroPacientes(val valor: String) {
    TODOS("Todos"),
    URGENTES("Urgentes"),
    OBSERVACION("Observacion"),
    CITAS("Con cita");

    companion object {
        val opciones = entries.map { it.valor }
    }
}

class MascotasViewModel(
    private val repository: MascotasRepository = MascotasRepository(),
    private val authRepository: AuthRepository = AuthRepository(),
    private val citasRepository: CitasRepository = CitasRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(MascotasUiState())
    val uiState: StateFlow<MascotasUiState> = _uiState

    fun iniciarSesion(correo: String, password: String) {
        validarCredenciales(correo, password)?.let { mensaje ->
            _uiState.update { it.copy(error = mensaje) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(autenticando = true, error = null, aviso = null) }
            authRepository.iniciarSesion(correo, password)
                .onSuccess { usuario ->
                    _uiState.update {
                        it.copy(
                            usuarioActual = usuario,
                            autenticando = false,
                            aviso = "Bienvenido, ${usuario.nombre}.",
                            error = null
                        )
                    }
                    cargarMascotas()
                    cargarCitas()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            autenticando = false,
                            error = error.message ?: "No se pudo iniciar sesion."
                        )
                    }
                }
        }
    }

    fun registrarUsuario(nombre: String, correo: String, password: String, rol: String) {
        validarRegistro(nombre, correo, password, rol)?.let { mensaje ->
            _uiState.update { it.copy(error = mensaje) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(autenticando = true, error = null, aviso = null) }
            authRepository.registrarUsuario(nombre, correo, password, rol)
                .onSuccess { usuario ->
                    _uiState.update {
                        it.copy(
                            usuarioActual = usuario,
                            autenticando = false,
                            aviso = "Cuenta creada para ${usuario.nombre}.",
                            error = null
                        )
                    }
                    cargarMascotas()
                    cargarCitas()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            autenticando = false,
                            error = error.message ?: "No se pudo crear la cuenta."
                        )
                    }
                }
        }
    }

    fun cerrarSesion() {
        _uiState.update {
            MascotasUiState(
                aviso = "Sesion cerrada."
            )
        }
    }

    fun actualizarBusqueda(valor: String) {
        _uiState.update { it.copy(busqueda = valor) }
    }

    fun actualizarFiltro(valor: String) {
        _uiState.update { it.copy(filtro = valor) }
    }

    fun cargarMascotas() {
        if (!_uiState.value.autenticado) return

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null, aviso = null) }
            repository.listarMascotas()
                .onSuccess { mascotas ->
                    _uiState.update {
                        it.copy(mascotas = mascotas, cargando = false, error = null)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(cargando = false, error = error.message ?: "No se pudo cargar el listado.")
                    }
                }
        }
    }

    fun cargarCitas() {
        if (!_uiState.value.autenticado) return

        viewModelScope.launch {
            _uiState.update { it.copy(cargandoCitas = true, error = null) }
            citasRepository.listarCitas()
                .onSuccess { citas ->
                    _uiState.update {
                        it.copy(citas = citas, cargandoCitas = false)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            cargandoCitas = false,
                            error = error.message ?: "No se pudo cargar la agenda."
                        )
                    }
                }
        }
    }

    fun registrarMascota(mascota: Mascota) {
        val paciente = mascota.normalizada()

        validar(paciente)?.let { mensaje ->
            _uiState.update { it.copy(error = mensaje) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null, aviso = null, cerrarFormulario = false) }
            repository.registrarMascota(paciente)
                .onSuccess { creada ->
                    _uiState.update {
                        it.copy(
                            mascotas = (listOf(creada) + it.mascotas.filterNot { actual -> actual.id == creada.id })
                                .ordenadas(),
                            guardando = false,
                            aviso = "Paciente ${creada.nombre.ifBlank { paciente.nombre }} guardado.",
                            error = null,
                            cerrarFormulario = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(guardando = false, error = error.message ?: "No se pudo registrar la mascota.")
                    }
                }
        }
    }

    fun actualizarMascota(mascota: Mascota) {
        val paciente = mascota.normalizada()

        if (paciente.id.isBlank()) {
            _uiState.update { it.copy(error = "No se encontro el ID del paciente.") }
            return
        }

        validar(paciente)?.let { mensaje ->
            _uiState.update { it.copy(error = mensaje) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null, aviso = null, cerrarFormulario = false) }
            repository.actualizarMascota(paciente)
                .onSuccess { actualizada ->
                    _uiState.update {
                        it.copy(
                            mascotas = it.mascotas.map { actual ->
                                if (actual.id == actualizada.id) actualizada else actual
                            }.ordenadas(),
                            guardando = false,
                            aviso = "Ficha de ${actualizada.nombre.ifBlank { paciente.nombre }} actualizada.",
                            error = null,
                            cerrarFormulario = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(guardando = false, error = error.message ?: "No se pudo actualizar el paciente.")
                    }
                }
        }
    }

    fun eliminarMascota(id: String) {
        if (id.isBlank()) {
            _uiState.update { it.copy(error = "No se encontro el ID del paciente.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(eliminandoId = id, error = null, aviso = null) }
            repository.eliminarMascota(id)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            mascotas = it.mascotas.filterNot { mascota -> mascota.id == id },
                            eliminandoId = null,
                            aviso = "Paciente eliminado."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            eliminandoId = null,
                            error = error.message ?: "No se pudo eliminar el paciente."
                        )
                    }
                }
        }
    }

    fun registrarCita(
        mascota: Mascota,
        fechaHora: String,
        motivo: String,
        responsable: String,
        notas: String,
        onCitaAgendada: (Cita) -> Unit = {}
    ) {
        val cita = Cita(
            idmascota = mascota.id,
            nombreMascota = mascota.nombre,
            fechaHora = fechaHora.trim(),
            motivo = motivo.trim(),
            responsable = responsable.trim(),
            notas = notas.trim(),
            estado = EstadoCita.PROGRAMADA.valor
        )

        validarCita(cita)?.let { mensaje ->
            _uiState.update { it.copy(error = mensaje) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardandoCita = true, error = null, aviso = null) }
            citasRepository.registrarCita(cita)
                .onSuccess { creada ->
                    runCatching { onCitaAgendada(creada) }
                    _uiState.update {
                        it.copy(
                            citas = (listOf(creada) + it.citas.filterNot { actual -> actual.id == creada.id })
                                .sortedBy { actual -> actual.fechaHora },
                            guardandoCita = false,
                            aviso = "Cita agendada para ${creada.nombreMascota.ifBlank { mascota.nombre }}."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            guardandoCita = false,
                            error = error.message ?: "No se pudo agendar la cita."
                        )
                    }
                }
        }
    }

    fun eliminarCita(
        id: String,
        onCitaEliminada: (String) -> Unit = {}
    ) {
        if (id.isBlank()) {
            _uiState.update { it.copy(error = "No se encontro la cita.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(eliminandoCitaId = id, error = null, aviso = null) }
            citasRepository.eliminarCita(id)
                .onSuccess {
                    runCatching { onCitaEliminada(id) }
                    _uiState.update {
                        it.copy(
                            citas = it.citas.filterNot { cita -> cita.id == id },
                            eliminandoCitaId = null,
                            aviso = "Cita eliminada."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            eliminandoCitaId = null,
                            error = error.message ?: "No se pudo eliminar la cita."
                        )
                    }
                }
        }
    }

    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }

    fun consumirAviso() {
        _uiState.update { it.copy(aviso = null) }
    }

    fun consumirFormularioCompletado() {
        _uiState.update { it.copy(cerrarFormulario = false) }
    }

    private fun validar(mascota: Mascota): String? {
        return when {
            mascota.nombre.isBlank() -> "Ingresa el nombre del paciente."
            mascota.especie.isBlank() -> "Ingresa la especie del paciente."
            mascota.raza.isBlank() -> "Ingresa la raza o variante."
            mascota.edad < 0 -> "Ingresa una edad valida."
            mascota.pesoKg < 0.0 -> "Ingresa un peso valido."
            mascota.tutorNombre.isBlank() -> "Ingresa el nombre del tutor."
            mascota.tutorTelefono.isBlank() -> "Ingresa el telefono del tutor."
            mascota.tutorCorreo.isNotBlank() && !mascota.tutorCorreo.contains("@") -> "Ingresa un correo valido o deja el campo vacio."
            mascota.motivoConsulta.isBlank() -> "Ingresa el motivo de consulta."
            else -> null
        }
    }

    private fun validarCita(cita: Cita): String? {
        return when {
            cita.idmascota.isBlank() -> "No se encontro el paciente para agendar."
            cita.fechaHora.isBlank() -> "Selecciona fecha y hora de la cita."
            cita.motivo.isBlank() -> "Ingresa el motivo de la cita."
            else -> null
        }
    }

    private fun validarCredenciales(correo: String, password: String): String? {
        return when {
            correo.isBlank() -> "Ingresa el correo."
            !correo.contains("@") -> "Ingresa un correo valido."
            password.isBlank() -> "Ingresa la contrasena."
            else -> null
        }
    }

    private fun validarRegistro(nombre: String, correo: String, password: String, rol: String): String? {
        return when {
            nombre.isBlank() -> "Ingresa el nombre del usuario."
            rol.isBlank() -> "Ingresa el rol del usuario."
            correo.isBlank() -> "Ingresa el correo."
            !correo.contains("@") -> "Ingresa un correo valido."
            password.length < 6 -> "La contrasena debe tener al menos 6 caracteres."
            else -> null
        }
    }
}

private fun Mascota.coincideConBusqueda(busqueda: String): Boolean {
    if (busqueda.isBlank()) return true
    val texto = listOf(
        nombre,
        especie,
        raza,
        tutorNombre,
        tutorTelefono,
        motivoConsulta,
        diagnostico,
        tratamiento,
        estadoClinico
    ).joinToString(" ")

    return texto.contains(busqueda.trim(), ignoreCase = true)
}

private fun Mascota.normalizada(): Mascota {
    return copy(
        nombre = nombre.trim(),
        especie = especie.trim(),
        raza = raza.trim(),
        sexo = sexo.trim(),
        color = color.trim(),
        tutorNombre = tutorNombre.trim(),
        tutorTelefono = tutorTelefono.trim(),
        tutorCorreo = tutorCorreo.trim(),
        alergias = alergias.trim(),
        medicamentos = medicamentos.trim(),
        motivoConsulta = motivoConsulta.trim(),
        diagnostico = diagnostico.trim(),
        tratamiento = tratamiento.trim(),
        proximaCita = proximaCita.trim(),
        estadoClinico = EstadoClinico.normalizar(estadoClinico)
    )
}

private fun List<Mascota>.ordenadas(): List<Mascota> {
    return sortedWith(
        compareByDescending<Mascota> { it.estadoClinico == EstadoClinico.URGENTE.valor }
            .thenByDescending { it.requiereSeguimiento }
            .thenBy { it.nombre }
    )
}
