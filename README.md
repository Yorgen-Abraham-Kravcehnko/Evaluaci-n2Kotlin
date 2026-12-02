# Tienda Departamental Rincón Sur – Control de Flujo y Accesos (DSY1105)

Aplicación móvil nativa en **Kotlin** y **Jetpack Compose (Material 3)** integrada con un microservicio propio en **Spring Boot** y consumo de una **API externa**, desarrollada para la **Evaluación Final Transversal (EFT)** de *Desarrollo de Aplicaciones Móviles (DSY1105)*.

## 1. Descripción del caso
La Tienda Departamental Rincón Sur cuenta con 4 accesos peatonales y necesita registrar el flujo diario de visitantes, diferenciando qué proporción **compra** y qué proporción solo **transita**, segmentando por sexo estimado y rango etario. El sistema combina respaldo local (**Room**) con sincronización hacia un microservicio propio (**Spring Boot + H2**) y consulta de próximos feriados de Chile mediante una **API externa** para planificar turnos y afluencia esperada.

## 2. Integrantes
* **Sebastián Curi** (`IgorEeyore`)
* **Luis Carvallo** (`Yorgen-Abraham-Kravcehnko`)

## 3. Funcionalidades implementadas
* **Autenticación y registro (`LoginScreen`, `RegisterScreen`)**
  * Validación en tiempo real por campo: correo corporativo `@rinconsur.cl`, RUT chileno con dígito verificador (módulo 11, acepta puntos y `K`), nombre solo letras y contraseña segura.
  * RUT y correo únicos con validación en repositorio e índices únicos en Room.
  * Contraseñas almacenadas con **SHA-256 y salt aleatorio por usuario** (`PasswordHasher`).
* **Sesión persistente (`SessionManager` – DataStore)**
  * Guarda únicamente el `id` del usuario para mantener la sesión activa entre reinicios de la app.
  * Cierre de sesión con confirmación.
* **Panel principal y API externa de feriados (`HomeScreen`, `TarjetaFeriados`)**
  * Selección de punto de acceso (1 a 4) y turno (Mañana / Tarde) con métricas del día en vivo.
  * Tarjeta de **Próximos Feriados (Chile)** consumida vía **Retrofit** desde la API externa **Nager v4**, con estados de carga, error sin red, botón **Reintentar** y actualización manual, totalmente desacoplada del microservicio propio.
* **Conteo CRUD conectado al microservicio (`ConteoCrudScreen`, `ConteoViewModel`, `RegistroRepository`)**
  * Registro rápido con `FilterChip` (Compró / Solo tránsito, sexo, rango etario), edición y eliminación con modales y resumen de cierre de turno.
  * Sincronización vía **Retrofit** con el microservicio Spring Boot (`GET`, `POST`, `PUT`, `DELETE`) al abrir el conteo y al guardar los cambios, usando Room como copia local para la interfaz y avisos con reintento ante fallos de conexión, sin perder ni duplicar registros.
* **Métricas e historial (`TotalesScreen`, `HistorialScreen`)**
  * Desglose por acceso y tarjetas agrupadas por fecha y turno.
  * Buscador normalizado (ignora tildes y `ñ`) por acceso, sexo, rango etario, turno u hora.
* **Recursos nativos**
  * **Vibración (`util/Vibrador.kt`):** 1 pulso al iniciar el conteo y 2 pulsos al finalizar el turno (permiso `VIBRATE`, `VibrationEffect` en API 26+ con soporte API 24–25).
  * **Cámara (`ProfileScreen`, `util/FotoPerfilStorage.kt`):** captura de foto de perfil con `ActivityResultContracts.TakePicturePreview`, almacenamiento interno y ruta persistida en Room.

## 4. Arquitectura
* **App móvil (MVVM):**
  * `data/local/`: entidades Room (`UserEntity`, `RegistroAccesoEntity`), DAOs y `AppDatabase`.
  * `data/remote/feriados/`: `FeriadoDto`, `FeriadosApi`, `FeriadosClient` (instancia Retrofit independiente para la API externa).
  * `data/remote/visitantes/`: `VisitanteDto` (`aEntidad`/`aDto`), `VisitantesApi`, `BackendClient` (instancia Retrofit para el microservicio propio).
  * `data/datastore/`: `SessionManager`.
  * `data/repository/`: `UserRepository`, `RegistroRepository`, `FeriadosRepository`.
  * `domain/validation/`: `Validators.kt`, `PasswordHasher.kt`.
  * `navigation/`: `Routes.kt`, `AppNavigation.kt`.
  * `ui/viewmodel/`: `AuthViewModel`, `ConteoViewModel`, `FeriadosViewModel` y sus factories.
  * `ui/screen/`, `ui/components/`: pantallas y componentes Compose (`TarjetaFeriados`, `AppTopBar`, etc.).
  * `util/`: `Vibrador`, `FotoPerfilStorage`.
* **Microservicio (`backend/`):**
  * Spring Boot 3, Java 17, Spring Web, Spring Data JPA, Jakarta Validation y base de datos **H2 persistente en archivo** (`./data/rinconsur`).
  * Paquete `cl.rinconsur.backend.visitante`: `Visitante`, `VisitanteRequest`, `VisitanteResponse`, `VisitanteRepository`, `VisitanteService`, `VisitanteController` y `DatosSinteticos` (48 visitantes precargados al primer arranque).
  * Paquete `cl.rinconsur.backend.common`: `ManejadorErrores`, `RecursoNoEncontradoException`.

## 5. Endpoints utilizados

### API externa – Nager Holidays v4
* **URL base:** `https://nagerholidays.com/`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v4/Holidays/{countryCode}/{year}` | Obtiene feriados del año para Chile (`countryCode = CL`). Si faltan feriados para completar los próximos 3, consulta automáticamente `year + 1`. |

### Microservicio propio – `rinconsur-backend`
* **URL local (PC):** `http://localhost:8080/api/visitantes`
* **URL desde emulador Android:** `http://10.0.2.2:8080/api/visitantes` (HTTP local habilitado solo para `10.0.2.2` y `localhost` en `app/src/main/res/xml/network_security_config.xml`)

| Método | Ruta | Respuesta | Descripción |
|---|---|---|---|
| `GET` | `/api/visitantes` | `200 OK` | Lista visitantes (acepta filtros opcionales `?fecha=dd-MM-yyyy&acceso=...`). |
| `GET` | `/api/visitantes/{id}` | `200 OK` / `404` | Obtiene un visitante por ID. |
| `POST` | `/api/visitantes` | `201 Created` / `400` | Crea un visitante validando acceso, turno, compra, sexo, rango etario, fecha y hora. |
| `PUT` | `/api/visitantes/{id}` | `200 OK` / `400` / `404` | Actualiza un visitante existente. |
| `DELETE` | `/api/visitantes/{id}` | `204 No Content` / `404` | Elimina un visitante por ID. |

## 6. Pasos para ejecutar

### A. Levantar el microservicio (Spring Boot)
1. Abrir la carpeta `backend/` en IntelliJ IDEA o VS Code (Java 17) y ejecutar `RinconsurBackendApplication`, o desde terminal:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
2. Verificar que responda en `http://localhost:8080/api/visitantes`.
3. Consola web H2 disponible en `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/rinconsur`, usuario: `sa`, contraseña vacía).

### B. Ejecutar la aplicación móvil (Android)
1. Abrir la raíz del repositorio en **Android Studio** y sincronizar Gradle.
2. Ejecutar en un emulador o dispositivo físico con **Android 7.0 (API 24)** o superior.
   * Desde el emulador, la app apunta automáticamente a `http://10.0.2.2:8080/`.
   * Como el backend escucha en `127.0.0.1:8080`, en un dispositivo físico conectado por USB se puede usar `adb reverse tcp:8080 tcp:8080` (apuntando `BackendClient.BASE_URL` a `http://localhost:8080/`), o bien configurar `server.address=0.0.0.0` y usar la IP local del PC en `BackendClient.kt` y `network_security_config.xml`.

### Usuarios de prueba (precargados)
| Usuario | Correo | Contraseña |
|---|---|---|
| Sebastián Curi – Operador | `colaborador@rinconsur.cl` | `Password123!` |
| Luis Carvallo – Supervisor | `admin@rinconsur.cl` | `Admin123!` |

## 7. Pruebas unitarias y cobertura (Kover)
El módulo Android cuenta con **82 pruebas unitarias JVM** en `app/src/test/java/com/example/ev2rinconsur/` utilizando **JUnit 4**, **MockK**, **kotlinx-coroutines-test** (`MainDispatcherRule`) y **OkHttp MockWebServer**, alcanzando **85,09% de cobertura de líneas** sobre el código lógico (umbral mínimo exigido: 80%):

| Archivo de pruebas | Tests | Qué valida |
|---|---:|---|
| `ValidatorsTest` | 15 | Nombre, `normalizeRut`, contraseña segura y confirmación |
| `EmailValidatorTest` | 8 | Correo corporativo `@rinconsur.cl`, normalización y rechazos |
| `RutValidatorTest` | 7 | RUT chileno módulo 11, puntos, `K` y formatos inválidos |
| `PasswordHasherTest` | 4 | Hash SHA-256 con salt aleatorio, verificación y formato hex |
| `UserRepositoryTest` | 8 | Login, seed inicial, registro con hash/salt y unicidad de correo/RUT |
| `RegistroRepositoryTest` | 12 | CRUD con `VisitantesApi` + Room, fallos sin corrupción local, mapeos DTO y `MockWebServer` |
| `FeriadosRepositoryTest` | 6 | Filtrado, orden, cruce de año, DTOs incompletos, errores y `MockWebServer` |
| `FeriadosViewModelTest` | 4 | Carga inicial, error de red, reintento y bloqueo de llamadas duplicadas |
| `AuthViewModelTest` | 9 | Sesión inicial, login, registro, validaciones y logout |
| `ConteoViewModelTest` | 9 | Sincronización, CRUD pendiente, guardado en backend y cierre de turno |

El backend incluye además `VisitanteControllerTest` (`backend/src/test`) validando los endpoints REST con MockMvc.

### Comandos de prueba y cobertura
```bash
# Ejecutar las 82 pruebas unitarias de la app
./gradlew testDebugUnitTest

# Verificar cobertura mínima del 80% con Kover
./gradlew koverVerifyDebug

# Generar reporte HTML de cobertura (app/build/reports/kover/htmlDebug/index.html)
./gradlew koverHtmlReportDebug

# Ejecutar pruebas del backend Spring Boot
cd backend && mvn test
```

## 8. APK firmado y KeyStore (`.jks`)
La firma de release está configurada en `app/build.gradle.kts` (`signingConfigs.create("release")`) leyendo las credenciales desde `keystore.properties` y la llave `app/rinconsur-release.jks` (alias `rinconsur`):

```bash
./gradlew assembleRelease
```

El APK firmado se genera en `app/build/outputs/apk/release/app-release.apk`.

### Verificación de la firma
```bash
apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
```
Resultado esperado: `Verified using v2 scheme (APK Signature Scheme v2): true`. El esquema v1 no se aplica porque el `minSdk` es 24 (Android 7.0), que ya verifica v2.

### Llave `.jks` en el repositorio
* Incluidas: `app/rinconsur-release.jks` y `keystore.properties`.
* **Excepción académica:** se suben porque la evaluación pide entregar la configuración técnica completa. La contraseña es exclusiva de este proyecto. En un proyecto real, el `.jks` y sus credenciales irían fuera del repositorio, en un gestor de secretos o en variables de entorno del servidor de compilación.

## 9. Colaboración (GitHub y Trello)
* **GitHub:** Trabajo dividido en ramas independientes por funcionalidad (`feat/calidad-entrega`, `feat/feriados-ui`, `feat/tests-s3`, `feat/docs-s4`) integradas mediante pull requests hacia `feat/calidad-entrega`, con commits individuales verificables por integrante. La rama `feat/tests-s2` fue reemplazada por `feat/tests-s3` y no se fusionó.
* **Trello:** Tablero con una tarjeta por tarea de la hoja de ruta (`L1`–`L7`, `S1`–`S4`, `C1`–`C2`) y responsable asignado.
