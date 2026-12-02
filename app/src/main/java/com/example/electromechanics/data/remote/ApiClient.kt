package com.example.electromechanics.data.remote

import okhttp3.OkHttpClient
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Emulador Android: 10.0.2.2 apunta al PC que ejecuta Docker.
// En un telefono fisico, sustituir por la IP LAN del PC.
object ApiConfig {
    const val HOST = "192.168.1.5" //10.0.2.2
}

data class CredencialesRequest(val rut: String, val password: String)

data class UsuarioDto(
    val id: String,
    val rut: String,
    val nombre: String?,
    val correo: String?,
    val rol: String
)

data class LoginResponseDto(val token: String, val usuario: UsuarioDto)

data class IniciarJornadaRequest(val latitud: Double?, val longitud: Double?)

data class CambiarRolRequest(val rol: String)

data class ActualizarPerfilRequest(val nombre: String?, val correo: String?)

data class RecuperarRequest(val rut: String)

data class RestablecerRequest(val rut: String, val codigo: String, val nuevaPassword: String)

data class MensajeDto(val mensaje: String? = null)

data class JornadaDto(
    val id: Long,
    val usuarioId: String,
    val inicio: String,
    val fin: String?,
    val estado: String,
    val latitud: Double?,
    val longitud: Double?
)

data class CrearReporteRequest(
    val titulo: String,
    val descripcion: String,
    val imagenUrl: String? = null
)

data class EstadoReporteRequest(val estado: String)

data class ImagenResponseDto(val imagenUrl: String)

data class ReporteDto(
    val id: Long,
    val usuarioId: String,
    val titulo: String,
    val descripcion: String,
    val imagenUrl: String?,
    val estado: String,
    val fechaCreacion: String
)

interface UsuarioApi {

    @PATCH("api/v1/usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: String, @Body request: CambiarRolRequest): UsuarioDto

    @PUT("api/v1/usuarios/{id}")
    suspend fun actualizarPerfil(@Path("id") id: String, @Body request: ActualizarPerfilRequest): UsuarioDto

    @POST("api/v1/usuarios/registro")
    suspend fun registrar(@Body request: CredencialesRequest): UsuarioDto

    @POST("api/v1/usuarios/login")
    suspend fun login(@Body request: CredencialesRequest): LoginResponseDto

    @GET("api/v1/usuarios")
    suspend fun listar(): List<UsuarioDto>

    @POST("api/v1/usuarios/recuperar")
    suspend fun solicitarRecuperacion(@Body request: RecuperarRequest): MensajeDto

    @POST("api/v1/usuarios/restablecer")
    suspend fun restablecer(@Body request: RestablecerRequest): MensajeDto
}

interface JornadaApi {
    @GET("api/v1/jornadas/mias")
    suspend fun mias(): List<JornadaDto>

    @GET("api/v1/jornadas")
    suspend fun todas(): List<JornadaDto>

    @POST("api/v1/jornadas/iniciar")
    suspend fun iniciar(@Body request: IniciarJornadaRequest): JornadaDto

    @PUT("api/v1/jornadas/finalizar")
    suspend fun finalizar(): JornadaDto
}

interface ReporteApi {
    @Multipart
    @POST("api/v1/reportes/imagenes")
    suspend fun subirImagen(@Part imagen: MultipartBody.Part): ImagenResponseDto

    @GET("api/v1/reportes/imagenes/{nombre}")
    suspend fun verImagen(@Path("nombre") nombre: String): ResponseBody

    @GET("api/v1/reportes/mios")
    suspend fun mios(): List<ReporteDto>

    @GET("api/v1/reportes")
    suspend fun todos(): List<ReporteDto>

    @POST("api/v1/reportes")
    suspend fun crear(@Body request: CrearReporteRequest): ReporteDto

    @PATCH("api/v1/reportes/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id") id: Long,
        @Body request: EstadoReporteRequest
    ): ReporteDto
}

object SessionManager {

    var token: String? = null
        private set

    var rol: String? = null
        private set

    var usuarioId: String? = null
        private set

    var usuario: UsuarioDto? = null
        private set

    fun iniciarSesion(respuesta: LoginResponseDto) {
        token = respuesta.token
        rol = respuesta.usuario.rol
        usuarioId = respuesta.usuario.id
        usuario = respuesta.usuario
    }

    fun actualizarPerfil(nombre: String?, correo: String?) {
        usuario = usuario?.copy(
            nombre = nombre,
            correo = correo
        )
    }

    fun cerrarSesion() {
        token = null
        rol = null
        usuarioId = null
        usuario = null
    }

    val esSupervisor: Boolean get() = rol == "SUPERVISOR"
}

object ApiClient {
    private val httpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val builder = chain.request().newBuilder()
            SessionManager.token?.let {
                builder.header("Authorization", "Bearer $it")
            }
            chain.proceed(builder.build())
        }
        .build()

    private fun retrofit(port: Int): Retrofit = Retrofit.Builder()
        .baseUrl("http://${ApiConfig.HOST}:$port/")
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val usuarios: UsuarioApi = retrofit(8081).create(UsuarioApi::class.java)
    val jornadas: JornadaApi = retrofit(8082).create(JornadaApi::class.java)
    val reportes: ReporteApi = retrofit(8083).create(ReporteApi::class.java)
}
