# rinconsur-backend

Microservicio de visitantes de Tienda Rincón Sur (Spring Boot 3, Java 17, JPA, H2 en archivo).

## Ejecutar
Abrir la carpeta en IntelliJ IDEA o VS Code (Extension Pack for Java) y ejecutar `RinconsurBackendApplication`,
o con Maven instalado: `mvn spring-boot:run`.

- API: http://localhost:8080/api/visitantes
- Consola H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/rinconsur`, usuario `sa`, sin contraseña)
- Desde el emulador Android la URL base es `http://10.0.2.2:8080/`.

## Endpoints
| Método | Ruta | Respuesta |
|---|---|---|
| GET | /api/visitantes?fecha=dd-MM-yyyy&acceso=... | 200, lista (filtros opcionales) |
| GET | /api/visitantes/{id} | 200, o 404 |
| POST | /api/visitantes | 201, o 400 con el detalle por campo |
| PUT | /api/visitantes/{id} | 200, 400 o 404 |
| DELETE | /api/visitantes/{id} | 204, o 404 |

Al primer arranque se cargan 48 visitantes sintéticos (4 días, 12 por día).

## Valores aceptados
Son los mismos que usa el formulario de la app:
- turno: `Turno Mañana (08:30 - 15:30)` o `Turno Tarde (15:30 - 21:30)`
- sexo: `Hombre`, `Mujer` u `Otro`
- rangoEtario: `Adolescente`, `Joven`, `Adulto` o `Tercera Edad`
