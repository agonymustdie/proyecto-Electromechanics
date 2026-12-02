# Electromechanics

Aplicación móvil Android orientada a la gestión de jornadas
laborales y reportes técnicos de trabajadores del área
electromecánica.

La aplicación permite registrar actividades laborales,
gestionar reportes, adjuntar evidencia fotográfica y
consultar información meteorológica.

## Integrantes

- Camilo Pedraza
- Brandon Lisboa

## Tecnologías utilizadas

### Aplicación móvil

- Kotlin
- Jetpack Compose
- Material Design 3
- Arquitectura MVVM
- Navigation Compose
- Retrofit
- OkHttp
- Gson
- Room
- Google Play Services Location
- Gradle

### Backend

- Java
- Spring Boot
- Maven
- PostgreSQL
- Docker
- JWT

### Pruebas y gestión del proyecto

- JUnit
- MockK
- Kotlin Coroutines Test
- Git
- GitHub
- Trello

## Funcionalidades

- Registro de usuarios.
- Inicio de sesión.
- Validación de RUT y formularios.
- Autenticación mediante JWT.
- Navegación según rol de usuario.
- Inicio y finalización de jornadas laborales.
- Registro de ubicación mediante GPS.
- Creación de reportes técnicos.
- Captura de fotografías.
- Almacenamiento local de borradores.
- Consulta de reportes y jornadas.
- Panel administrativo.
- Consulta de usuarios.
- Consulta de información meteorológica.

## Arquitectura

El proyecto utiliza el patrón MVVM (Model-View-ViewModel)
para separar la interfaz gráfica, la lógica de negocio
y el acceso a los datos.

### Estructura del proyecto

- data/database: configuración de Room.
- data/local: entidades y DAO.
- data/remote: conexión con servicios REST.
- model: modelos de datos.
- ui/components: componentes reutilizables.
- ui/navigation: navegación.
- ui/screens: pantallas.
- ui/viewmodel: estados y lógica de la aplicación.
- ui/theme: diseño visual.
- util: funciones de validación.

## Roles de usuario

### Trabajador

- Gestionar su jornada laboral.
- Crear y consultar sus reportes.
- Adjuntar evidencia fotográfica.
- Guardar borradores localmente.
- Consultar información meteorológica.

### Supervisor

- Consultar usuarios registrados.
- Consultar jornadas laborales.
- Consultar reportes técnicos.
- Visualizar evidencia fotográfica.

## Microservicios

La aplicación se comunica con los microservicios
mediante Retrofit y peticiones HTTP.

| Microservicio | Puerto |
|---|---|
| usuario-service | 8081 |
| jornada-service | 8082 |
| reporte-service | 8083 |

### Usuario Service

| Método | Endpoint |
|---|---|
| POST | /api/v1/usuarios/registro |
| POST | /api/v1/usuarios/login |
| GET | /api/v1/usuarios |

### Jornada Service

| Método | Endpoint |
|---|---|
| GET | /api/v1/jornadas |
| GET | /api/v1/jornadas/mias |
| POST | /api/v1/jornadas/iniciar |
| PUT | /api/v1/jornadas/finalizar |

### Reporte Service

| Método | Endpoint |
|---|---|
| GET | /api/v1/reportes |
| GET | /api/v1/reportes/mios |
| POST | /api/v1/reportes |
| PATCH | /api/v1/reportes/{id}/estado |
| POST | /api/v1/reportes/imagenes |
| GET | /api/v1/reportes/imagenes/{nombre} |

## API externa

Se utiliza Open-Meteo para obtener información
meteorológica de Santiago de Chile.

URL base:

https://api.open-meteo.com/

Endpoint:

GET /v1/forecast

Información obtenida:

- Temperatura actual.
- Velocidad del viento.
- Condición meteorológica.

La información se obtiene mediante Retrofit y se
visualiza en la pantalla principal del trabajador.

## Persistencia de datos

### Persistencia local

Se utiliza Room para almacenar borradores de reportes
en el dispositivo.

El usuario puede guardar, recuperar y eliminar sus
borradores sin depender del servidor.

### Persistencia externa

Los microservicios gestionan la información de usuarios,
jornadas y reportes mediante PostgreSQL.

## Recursos nativos

### Cámara

Permite capturar fotografías para adjuntarlas como
evidencia en los reportes técnicos.

### GPS

Permite obtener las coordenadas geográficas del
trabajador al iniciar una jornada laboral.

## Pruebas unitarias

Se utilizan JUnit, MockK y Kotlin Coroutines Test
para evaluar la lógica de la aplicación.

Las pruebas incluyen:

- Validación de RUT.
- Inicio de sesión.
- Registro de usuarios.
- Gestión de sesiones.
- Gestión de jornadas.
- Gestión de reportes.
- Persistencia de borradores.
- Información meteorológica.
- Manejo de errores.
- ViewModels administrativos.

### Ejecutar pruebas

```bash
./gradlew testDebugUnitTest
```

### Generar informe de cobertura

```bash
./gradlew createDebugUnitTestCoverageReport
```

El informe se genera en:

app/build/reports/coverage/test/debug/index.html

## Requisitos de ejecución

- Android Studio.
- Android SDK.
- Dispositivo Android o emulador con API 24 o superior.
- Docker para la ejecución del backend.
- Conexión a Internet para consultar Open-Meteo.

## Instalación y ejecución

1. Clonar el repositorio de la aplicación móvil.
2. Abrir el proyecto en Android Studio.
3. Sincronizar las dependencias de Gradle.
4. Clonar y levantar los microservicios del backend.
5. Configurar la dirección del servidor en ApiClient.kt.
6. Ejecutar la aplicación en un emulador o dispositivo.

Para un emulador Android con el backend ejecutándose
en el mismo computador se utiliza la dirección:

10.0.2.2

Para un dispositivo físico se debe utilizar una
dirección accesible del servidor.

## APK firmado

La aplicación cuenta con una configuración de firma
digital mediante Gradle y un almacén de claves JKS.

La configuración se obtiene desde un archivo local
keystore.properties, que contiene las propiedades:

- storeFile
- storePassword
- keyAlias
- keyPassword

El almacén de claves utilizado es electromechanics.jks.

Las credenciales de firma no se almacenan en GitHub.

### Generar APK firmado

Con el almacén de claves y las propiedades de firma
configuradas, ejecutar:

```bash
./gradlew assembleRelease
```

Ubicación del APK generado:

app/build/outputs/apk/release/app-release.apk

## Repositorios

### Aplicación móvil

https://github.com/agonymustdie/proyecto-Electromechanics

### Backend

https://github.com/BrandonLisboa/Electromechanics_backend

## Proyecto académico

Duoc UC

Carrera: Analista Programador

Asignatura: Desarrollo de Aplicaciones Móviles

Evaluación Final Transversal

## Gestión del proyecto

La planificación, distribución de tareas y seguimiento
del desarrollo se realizan mediante Trello.

https://trello.com/b/60sc3ntI/proyecto-electromechanics