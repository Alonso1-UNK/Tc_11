package com.example.tc_11.data

data class Mascota(
    val id: String = "",
    val nombre: String = "",
    val especie: String = "",
    val raza: String = "",
    val edad: Int = 0,
    val sexo: String = "",
    val pesoKg: Double = 0.0,
    val color: String = "",
    val tutorNombre: String = "",
    val tutorTelefono: String = "",
    val tutorCorreo: String = "",
    val esterilizado: Boolean = false,
    val vacunasAlDia: Boolean = false,
    val alergias: String = "",
    val medicamentos: String = "",
    val motivoConsulta: String = "",
    val diagnostico: String = "",
    val tratamiento: String = "",
    val proximaCita: String = "",
    val estadoClinico: String = EstadoClinico.ESTABLE.valor,
    val fechaRegistro: String = ""
) {
    val requiereSeguimiento: Boolean
        get() = estadoClinico == EstadoClinico.URGENTE.valor ||
            estadoClinico == EstadoClinico.OBSERVACION.valor ||
            proximaCita.isNotBlank()

    val edadDescripcion: String
        get() = if (edad == 1) "1 anio" else "$edad anios"

    val pesoDescripcion: String
        get() = if (pesoKg > 0.0) "${pesoKg.formatKg()} kg" else "Sin peso"
}

enum class EstadoClinico(val valor: String) {
    ESTABLE("Estable"),
    OBSERVACION("Observacion"),
    URGENTE("Urgente");

    companion object {
        val opciones = entries.map { it.valor }

        fun normalizar(valor: String): String {
            return opciones.firstOrNull { it.equals(valor, ignoreCase = true) } ?: ESTABLE.valor
        }
    }
}

private fun Double.formatKg(): String {
    return if (this % 1.0 == 0.0) {
        toInt().toString()
    } else {
        String.format("%.1f", this)
    }
}
