# ms-onclass-capacidades

Microservicio que administra las capacidades y las tecnologías que agrupan.

Forma parte de On-Class, una plataforma para organizar bootcamps de tecnología.

## Tecnologías

Java 21, Spring Boot 4.2, WebFlux, WebClient, R2DBC, PostgreSQL, Flyway y Gradle multimódulo, a partir del [Scaffold Clean Architecture de Bancolombia](https://github.com/bancolombia/scaffold-clean-architecture).

## Estructura

| Módulo | Responsabilidad |
|---|---|
| `domain/model` | Modelos y puertos de salida (`gateways`) |
| `domain/usecase` | Casos de uso; solo depende de `model` |
| `infrastructure/entry-points` | Adaptadores de entrada |
| `infrastructure/driven-adapters` | Adaptadores de salida: PostgreSQL y `ms-onclass-tecnologias` |
| `applications/app-service` | Arranque, configuración y ensamblaje de los módulos |

## Levantar el servicio

Requiere JDK 21, Docker y `ms-onclass-tecnologias` en ejecución.

1. Copia `.env.example` como `.env` y completa el usuario y la contraseña de la base, y la ruta de la llave pública RSA que verifica los tokens. Debe ser la misma llave de `ms-onclass-tecnologias`. El archivo `.env` no se versiona.
2. Levanta PostgreSQL:

   ```bash
   docker compose up -d --wait
   ```

3. Arranca el servicio. Flyway crea las tablas:

   ```bash
   ./gradlew bootRun
   ```

El servicio queda en `http://localhost:8082`, PostgreSQL en el puerto 5434 y la documentación en `http://localhost:8082/swagger-ui.html`.

`TECHNOLOGIES_URL` indica dónde está `ms-onclass-tecnologias` y `TECHNOLOGIES_TIMEOUT`, cuánto se espera su respuesta.

## Endpoints

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/capabilities` | `ADMIN` | Registra una capacidad con sus tecnologías |

```json
{
  "name": "Backend",
  "description": "Desarrollo de servicios y APIs",
  "technologyIds": [1, 2, 3]
}
```

El token es un JWT firmado con RS256 que lleva el rol en el claim `roles`, por ejemplo `["ADMIN"]`.

| Estado | Cuándo |
|---|---|
| 201 | Capacidad registrada |
| 400 | Cuerpo inválido, campo vacío, nombre de más de 50 caracteres, descripción de más de 90, menos de 3 tecnologías, más de 20, repetidas o inexistentes |
| 401 | Token ausente, inválido o vencido |
| 403 | El usuario no es administrador |
| 409 | El nombre ya existe, sin distinguir mayúsculas |
| 415 | El contenido no es JSON |
| 503 | `ms-onclass-tecnologias` falla o no responde a tiempo; la capacidad no se guarda |

Los errores tienen la forma `{"code": "...", "message": "..."}`.

## Decisiones

- **Rutas versionadas:** los endpoints de negocio cuelgan de `/api/v1`, así un cambio incompatible puede salir en `/api/v2` sin romper a quien ya consume la API.
- **La relación vive en este servicio:** la capacidad exige entre 3 y 20 tecnologías, así que guarda su lista en `capability_technologies`. Como la tecnología está en otra base, no hay llave foránea y su existencia se verifica por HTTP.
- **Una sola llamada:** se consultan todas las tecnologías con `GET /api/v1/technologies?ids=`, después de validar los datos y el nombre.
- **Mismo token:** la llamada reenvía el JWT del administrador, sin credenciales propias entre servicios.
- **Todo o nada:** la capacidad y sus tecnologías se guardan en una transacción reactiva dentro del adaptador. La llamada HTTP ocurre antes, para no retener una conexión de la base mientras se espera.
- **Reglas en el dominio:** se validan en `Capability`, sin repetirlas en el DTO.
- **Nombre único en dos niveles:** el caso de uso consulta antes de guardar y un índice único sobre `lower(name)` cubre las peticiones simultáneas. Ambos responden 409.

## Compilar y probar

```bash
./gradlew build
```

Los tests unitarios cubren las reglas de negocio y la compilación incluye los tests de arquitectura. Para validar las dependencias entre módulos:

```bash
./gradlew validateStructure
```
