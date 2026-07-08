package com.example.tc_11.data

data class Cita(
    val id: String = "",
    val idmascota: String = "",
    val nombreMascota: String = "",
    val fechaHora: String = "",
    val motivo: String = "",
    val responsable: String = "",
    val notas: String = "",
    val estado: String = EstadoCita.PROGRAMADA.valor
)

enum class EstadoCita(val valor: String) {
    PROGRAMADA("Programada"),
    COMPLETADA("Completada"),
    CANCELADA("Cancelada");

    companion object {
        fun normalizar(valor: String): String {
            return entries.firstOrNull { it.valor.equals(valor, ignoreCase = true) }?.valor
                ?: PROGRAMADA.valor
        }
    }
}
