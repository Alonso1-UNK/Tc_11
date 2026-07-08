package com.example.tc_11.data.repository

import com.example.tc_11.data.Mascota
import com.example.tc_11.data.remote.MascotasApiService
import com.example.tc_11.data.remote.RetrofitClient
import com.example.tc_11.data.remote.dto.ApiError
import com.example.tc_11.data.remote.dto.toDomain
import com.example.tc_11.data.remote.dto.toRequest
import retrofit2.HttpException
import java.io.IOException

class MascotasRepository(
    private val apiProvider: () -> MascotasApiService = { RetrofitClient.createMascotasService() }
) {
    suspend fun listarMascotas(): Result<List<Mascota>> {
        return runCatching {
            val api = apiProvider()
            val response = api.listarMascotas(limit = 50)
            if (!response.success) throw IOException(response.error.toMessage())
            response.data?.items.orEmpty()
                .map { it.toDomain() }
                .sortedWith(compareByDescending<Mascota> { it.requiereSeguimiento }.thenBy { it.nombre })
        }.mapFailure()
    }

    suspend fun registrarMascota(mascota: Mascota): Result<Mascota> {
        return runCatching {
            val api = apiProvider()
            val response = api.registrarMascota(mascota.toRequest())
            if (!response.success) throw IOException(response.error.toMessage())
            response.data?.toDomain() ?: throw IOException("La respuesta no trajo la mascota registrada.")
        }.mapFailure()
    }

    suspend fun actualizarMascota(mascota: Mascota): Result<Mascota> {
        return runCatching {
            val api = apiProvider()
            val response = api.actualizarMascota(mascota.id, mascota.toRequest())
            if (!response.success) throw IOException(response.error.toMessage())
            response.data?.toDomain() ?: throw IOException("La respuesta no trajo la mascota actualizada.")
        }.mapFailure()
    }

    suspend fun eliminarMascota(id: String): Result<Unit> {
        return runCatching {
            val api = apiProvider()
            api.eliminarMascota(id)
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
            400 -> "Revisa los datos ingresados."
            401 -> "No tienes permiso para realizar esta accion."
            403 -> "No tienes permiso para realizar esta accion."
            404 -> "No se encontro la informacion solicitada."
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
