package com.example.tc_11.data.repository

import com.example.tc_11.data.Cita
import com.example.tc_11.data.remote.MascotasApiService
import com.example.tc_11.data.remote.RetrofitClient
import com.example.tc_11.data.remote.dto.ApiError
import com.example.tc_11.data.remote.dto.toDomain
import com.example.tc_11.data.remote.dto.toRequest
import retrofit2.HttpException
import java.io.IOException

class CitasRepository(
    private val apiProvider: () -> MascotasApiService = { RetrofitClient.createMascotasService() }
) {
    suspend fun listarCitas(idmascota: String? = null): Result<List<Cita>> {
        return runCatching {
            val response = apiProvider().listarCitas(limit = 50, idmascota = idmascota)
            if (!response.success) throw IOException(response.error.toMessage())
            response.data?.items.orEmpty()
                .map { it.toDomain() }
                .sortedBy { it.fechaHora }
        }.mapFailure()
    }

    suspend fun registrarCita(cita: Cita): Result<Cita> {
        return runCatching {
            val response = apiProvider().registrarCita(cita.toRequest())
            if (!response.success) throw IOException(response.error.toMessage())
            response.data?.toDomain() ?: throw IOException("No se pudo guardar la cita.")
        }.mapFailure()
    }

    suspend fun eliminarCita(id: String): Result<Unit> {
        return runCatching {
            apiProvider().eliminarCita(id)
        }.mapFailure()
    }

    private fun ApiError?.toMessage(): String {
        if (this == null) return "La operacion no fue exitosa."
        val detailMessages = details.orEmpty()
            .mapNotNull { it.message }
            .filter(String::isNotBlank)
            .joinToString()

        return when {
            message == "Validation failed" && detailMessages.isNotBlank() -> "Revisa estos campos: $detailMessages"
            message == "Validation failed" -> "Revisa los datos ingresados."
            message == "Internal Server Error" -> "No se pudo completar la operacion. Intenta nuevamente."
            message == "Method Not Allowed" -> "Esta accion no esta disponible por ahora."
            !message.isNullOrBlank() && detailMessages.isNotBlank() -> "$message: $detailMessages"
            !message.isNullOrBlank() -> message
            detailMessages.isNotBlank() -> detailMessages
            else -> "La operacion no fue exitosa."
        }
    }

    private fun <T> Result<T>.mapFailure(): Result<T> {
        return fold(
            onSuccess = { Result.success(it) },
            onFailure = { error ->
                Result.failure(
                    when (error) {
                        is IllegalArgumentException -> IOException(error.message ?: "Configuracion invalida.")
                        is HttpException -> IOException(error.toUserMessage())
                        is IOException -> IOException(error.toUserMessage())
                        else -> IOException("Ocurrio un problema inesperado. Intenta nuevamente.")
                    }
                )
            }
        )
    }

    private fun HttpException.toUserMessage(): String {
        return when (code()) {
            400 -> "Revisa los datos de la cita."
            401 -> "No tienes permiso para realizar esta accion."
            403 -> "No tienes permiso para realizar esta accion."
            404 -> "No se encontro la cita solicitada."
            405 -> "Esta accion no esta disponible por ahora."
            in 500..599 -> "No se pudo completar la operacion. Intenta mas tarde."
            else -> "No se pudo completar la operacion. Intenta nuevamente."
        }
    }

    private fun IOException.toUserMessage(): String {
        val rawMessage = message.orEmpty()
        val networkError = listOf(
            "Unable to resolve host",
            "failed to connect",
            "timeout",
            "Permission denied",
            "Socket",
            "Canceled"
        ).any { rawMessage.contains(it, ignoreCase = true) }

        return if (networkError || rawMessage.isBlank()) {
            "No se pudo conectar. Revisa tu conexion e intenta nuevamente."
        } else {
            rawMessage
        }
    }
}
