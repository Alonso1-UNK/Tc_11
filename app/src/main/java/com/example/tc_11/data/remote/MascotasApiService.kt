package com.example.tc_11.data.remote

import com.example.tc_11.data.remote.dto.ApiResponse
import com.example.tc_11.data.remote.dto.AuthDto
import com.example.tc_11.data.remote.dto.CitaDto
import com.example.tc_11.data.remote.dto.CitaRequest
import com.example.tc_11.data.remote.dto.CitasPageDto
import com.example.tc_11.data.remote.dto.LoginRequest
import com.example.tc_11.data.remote.dto.MascotaDto
import com.example.tc_11.data.remote.dto.MascotaRequest
import com.example.tc_11.data.remote.dto.MascotasPageDto
import com.example.tc_11.data.remote.dto.RegistroUsuarioRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MascotasApiService {
    @POST("auth/login")
    suspend fun iniciarSesion(
        @Body request: LoginRequest
    ): ApiResponse<AuthDto>

    @POST("auth/register")
    suspend fun registrarUsuario(
        @Body request: RegistroUsuarioRequest
    ): ApiResponse<AuthDto>

    @GET("mascotas")
    suspend fun listarMascotas(
        @Query("limit") limit: Int = 50
    ): ApiResponse<MascotasPageDto>

    @POST("mascotas")
    suspend fun registrarMascota(
        @Body request: MascotaRequest
    ): ApiResponse<MascotaDto>

    @PUT("mascotas/{id}")
    suspend fun actualizarMascota(
        @Path("id") id: String,
        @Body request: MascotaRequest
    ): ApiResponse<MascotaDto>

    @DELETE("mascotas/{id}")
    suspend fun eliminarMascota(
        @Path("id") id: String
    )

    @GET("citas")
    suspend fun listarCitas(
        @Query("limit") limit: Int = 50,
        @Query("idmascota") idmascota: String? = null
    ): ApiResponse<CitasPageDto>

    @POST("citas")
    suspend fun registrarCita(
        @Body request: CitaRequest
    ): ApiResponse<CitaDto>

    @DELETE("citas/{id}")
    suspend fun eliminarCita(
        @Path("id") id: String
    )
}
