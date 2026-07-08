package com.example.tc_11.data.repository

import com.example.tc_11.data.Usuario
import com.example.tc_11.data.remote.MascotasApiService
import com.example.tc_11.data.remote.RetrofitClient
import com.example.tc_11.data.remote.dto.ApiError
import com.example.tc_11.data.remote.dto.LoginRequest
import com.example.tc_11.data.remote.dto.RegistroUsuarioRequest
import com.example.tc_11.data.remote.dto.toDomain
import retrofit2.HttpException
import java.io.IOException

class AuthRepository(
    private val apiProvider: () -> MascotasApiService = { RetrofitClient.createMascotasService() }
) {
    suspend fun iniciarSesion(correo: String, password: String): Result<Usuario> {
        return runCatching {
            val response = apiProvider().iniciarSesion(
                LoginRequest(correo = correo.trim(), password = password)
            )
            if (!response.success) throw IOException(response.error.toMessage())
            response.data?.usuario?.toDomain()
                ?: throw IOException("La respuesta no trajo el usuario.")
        }.mapFailure()
    }

    suspend fun registrarUsuario(
        nombre: String,
        correo: String,
        password: String,
        rol: String
    ): Result<Usuario> {
        return runCatching {
            val response = apiProvider().registrarUsuario(
                RegistroUsuarioRequest(
                    nombre = nombre.trim(),
                    correo = correo.trim(),
                    password = password,
                    rol = rol.trim()
                )
            )
            if (!response.success) throw IOException(response.error.toMessage())
            response.data?.usuario?.toDomain()
                ?: throw IOException("La respuesta no trajo el usuario registrado.")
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
            401 -> "Correo o contrasena incorrectos."
            403 -> "No tienes permiso para ingresar."
            404 -> "No se pudo abrir el ingreso. Intenta mas tarde."
            405 -> "Esta accion no esta disponible por ahora."
            in 500..599 -> "No pudimos ingresar en este momento. Intenta mas tarde."
            else -> "No se pudo completar el ingreso. Intenta nuevamente."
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
