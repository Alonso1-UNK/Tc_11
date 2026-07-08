package com.example.tc_11.data.remote.dto

import com.example.tc_11.data.EstadoClinico
import com.example.tc_11.data.Cita
import com.example.tc_11.data.EstadoCita
import com.example.tc_11.data.Mascota
import com.example.tc_11.data.Usuario

data class ApiResponse<T>(
    val success: Boolean = false,
    val data: T? = null,
    val error: ApiError? = null,
    val timestamp: String? = null
)

data class ApiError(
    val message: String? = null,
    val details: List<ApiErrorDetail>? = null
)

data class ApiErrorDetail(
    val field: String? = null,
    val message: String? = null
)

data class MascotasPageDto(
    val items: List<MascotaDto>? = null,
    val nextKey: String? = null
)

data class CitasPageDto(
    val items: List<CitaDto>? = null,
    val nextKey: String? = null
)

data class AuthDto(
    val usuario: UsuarioDto? = null,
    val token: String? = null
)

data class UsuarioDto(
    val id: String? = null,
    val idusuario: String? = null,
    val nombre: String? = null,
    val correo: String? = null,
    val rol: String? = null
)

data class LoginRequest(
    val correo: String,
    val password: String
)

data class RegistroUsuarioRequest(
    val nombre: String,
    val correo: String,
    val password: String,
    val rol: String
)

data class CitaDto(
    val id: String? = null,
    val idcita: String? = null,
    val idmascota: String? = null,
    val nombreMascota: String? = null,
    val fechaHora: String? = null,
    val motivo: String? = null,
    val responsable: String? = null,
    val notas: String? = null,
    val estado: String? = null
)

data class CitaRequest(
    val idmascota: String,
    val nombreMascota: String,
    val fechaHora: String,
    val motivo: String,
    val responsable: String,
    val notas: String,
    val estado: String
)

data class MascotaDto(
    val id: String? = null,
    val idmascota: String? = null,
    val nombre: String? = null,
    val especie: String? = null,
    val tipo: String? = null,
    val raza: String? = null,
    val edad: Int? = null,
    val sexo: String? = null,
    val pesoKg: Double? = null,
    val color: String? = null,
    val tutorNombre: String? = null,
    val tutorTelefono: String? = null,
    val tutorCorreo: String? = null,
    val esterilizado: Boolean? = null,
    val vacunasAlDia: Boolean? = null,
    val alergias: String? = null,
    val medicamentos: String? = null,
    val motivoConsulta: String? = null,
    val diagnostico: String? = null,
    val tratamiento: String? = null,
    val proximaCita: String? = null,
    val estadoClinico: String? = null,
    val fechaRegistro: String? = null
)

data class MascotaRequest(
    val nombre: String,
    val especie: String,
    val raza: String,
    val edad: Int,
    val sexo: String,
    val pesoKg: Double,
    val color: String,
    val tutorNombre: String,
    val tutorTelefono: String,
    val tutorCorreo: String,
    val esterilizado: Boolean,
    val vacunasAlDia: Boolean,
    val alergias: String,
    val medicamentos: String,
    val motivoConsulta: String,
    val diagnostico: String,
    val tratamiento: String,
    val proximaCita: String,
    val estadoClinico: String
)

fun MascotaDto.toDomain(): Mascota {
    return Mascota(
        id = idmascota ?: id.orEmpty(),
        nombre = nombre.orEmpty(),
        especie = especie ?: tipo.orEmpty(),
        raza = raza.orEmpty(),
        edad = edad ?: 0,
        sexo = sexo.orEmpty(),
        pesoKg = pesoKg ?: 0.0,
        color = color.orEmpty(),
        tutorNombre = tutorNombre.orEmpty(),
        tutorTelefono = tutorTelefono.orEmpty(),
        tutorCorreo = tutorCorreo.orEmpty(),
        esterilizado = esterilizado ?: false,
        vacunasAlDia = vacunasAlDia ?: false,
        alergias = alergias.orEmpty(),
        medicamentos = medicamentos.orEmpty(),
        motivoConsulta = motivoConsulta.orEmpty(),
        diagnostico = diagnostico.orEmpty(),
        tratamiento = tratamiento.orEmpty(),
        proximaCita = proximaCita.orEmpty(),
        estadoClinico = EstadoClinico.normalizar(estadoClinico.orEmpty()),
        fechaRegistro = fechaRegistro.orEmpty()
    )
}

fun Mascota.toRequest(): MascotaRequest {
    return MascotaRequest(
        nombre = nombre,
        especie = especie,
        raza = raza,
        edad = edad,
        sexo = sexo,
        pesoKg = pesoKg,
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
        proximaCita = proximaCita,
        estadoClinico = EstadoClinico.normalizar(estadoClinico)
    )
}

fun UsuarioDto.toDomain(): Usuario {
    return Usuario(
        id = idusuario ?: id.orEmpty(),
        nombre = nombre.orEmpty(),
        correo = correo.orEmpty(),
        rol = rol.orEmpty()
    )
}

fun CitaDto.toDomain(): Cita {
    return Cita(
        id = idcita ?: id.orEmpty(),
        idmascota = idmascota.orEmpty(),
        nombreMascota = nombreMascota.orEmpty(),
        fechaHora = fechaHora.orEmpty(),
        motivo = motivo.orEmpty(),
        responsable = responsable.orEmpty(),
        notas = notas.orEmpty(),
        estado = EstadoCita.normalizar(estado.orEmpty())
    )
}

fun Cita.toRequest(): CitaRequest {
    return CitaRequest(
        idmascota = idmascota,
        nombreMascota = nombreMascota,
        fechaHora = fechaHora,
        motivo = motivo,
        responsable = responsable,
        notas = notas,
        estado = EstadoCita.normalizar(estado)
    )
}
