package com.example.appmovil.retrofit

import com.example.appmovil.repository.models.Asignacion
import com.example.appmovil.repository.models.Empresa
import com.example.appmovil.repository.models.Maquina
import com.example.appmovil.repository.models.Sucursal
import com.example.appmovil.repository.models.Usuario
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class LoginRequestDto(val email: String, val password: String)
data class EstadoDto(val estado: String)

/**
 * Contrato REST del backend Spring Boot (BackendInduztek).
 * Los modelos Room se reutilizan para catálogo; las mediciones y los informes
 * usan DTOs que NO incluyen rutas locales (`fotoPath`/`pdfPath`).
 */
interface InduztekApi {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Usuario

    @GET("api/usuarios")
    suspend fun getUsuarios(): List<Usuario>

    @POST("api/usuarios")
    suspend fun crearUsuario(@Body usuario: Usuario): Usuario

    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(@Path("id") id: Long, @Body usuario: Usuario): Usuario

    @PATCH("api/usuarios/{id}/estado")
    suspend fun cambiarEstadoUsuario(@Path("id") id: Long, @Body estado: EstadoDto): Usuario

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long)

    @GET("api/empresas")
    suspend fun getEmpresas(): List<Empresa>

    @POST("api/empresas")
    suspend fun crearEmpresa(@Body empresa: Empresa): Empresa

    @PUT("api/empresas/{id}")
    suspend fun actualizarEmpresa(@Path("id") id: Long, @Body empresa: Empresa): Empresa

    @DELETE("api/empresas/{id}")
    suspend fun eliminarEmpresa(@Path("id") id: Long)

    @GET("api/sucursales")
    suspend fun getSucursales(@Query("empresaId") empresaId: Long? = null): List<Sucursal>

    @POST("api/sucursales")
    suspend fun crearSucursal(@Body sucursal: Sucursal): Sucursal

    @PUT("api/sucursales/{id}")
    suspend fun actualizarSucursal(@Path("id") id: Long, @Body sucursal: Sucursal): Sucursal

    @DELETE("api/sucursales/{id}")
    suspend fun eliminarSucursal(@Path("id") id: Long)

    @GET("api/maquinas")
    suspend fun getMaquinas(@Query("sucursalId") sucursalId: Long? = null): List<Maquina>

    @POST("api/maquinas")
    suspend fun crearMaquina(@Body maquina: Maquina): Maquina

    @PUT("api/maquinas/{id}")
    suspend fun actualizarMaquina(@Path("id") id: Long, @Body maquina: Maquina): Maquina

    @DELETE("api/maquinas/{id}")
    suspend fun eliminarMaquina(@Path("id") id: Long)

    @GET("api/mediciones")
    suspend fun getMediciones(@Query("maquinaId") maquinaId: Long? = null): List<MedicionDto>

    @POST("api/mediciones")
    suspend fun crearMedicion(@Body medicion: MedicionDto): MedicionDto

    @PUT("api/mediciones/{id}")
    suspend fun actualizarMedicion(@Path("id") id: Long, @Body medicion: MedicionDto): MedicionDto

    @DELETE("api/mediciones/{id}")
    suspend fun eliminarMedicion(@Path("id") id: Long)

    @GET("api/informes")
    suspend fun getInformes(): List<InformeDto>

    @POST("api/informes")
    suspend fun crearInforme(@Body informe: InformeDto): InformeDto

    @PUT("api/informes/{id}")
    suspend fun actualizarInforme(@Path("id") id: Long, @Body informe: InformeDto): InformeDto

    @DELETE("api/informes/{id}")
    suspend fun eliminarInforme(@Path("id") id: Long)

    @GET("api/asignaciones")
    suspend fun getAsignaciones(): List<Asignacion>

    @POST("api/asignaciones")
    suspend fun crearAsignacion(@Body asignacion: Asignacion): Asignacion

    @DELETE("api/asignaciones/{usuarioId}/{sucursalId}")
    suspend fun eliminarAsignacion(
        @Path("usuarioId") usuarioId: Long,
        @Path("sucursalId") sucursalId: Long
    )
}
