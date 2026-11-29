# Tabla de errores — Sistema de Gestión de Inventario (Taller Mecánico)

Documento generado a partir del catálogo único `ErrorCode` y las políticas en `common/error`, que consumen
`GlobalExceptionHandler`, `ErrorResponseWriter`, `TokenAuthenticationEntryPoint`, `JwtAuthFilter`,
`LoginRateLimitFilter`, `UsuarioRateLimitFilter`, `SecurityConfig` y `AuditoriaResultadoResolver`.

## 1. Contrato de error

Todos los errores controlados (excepciones de dominio, validación y seguridad) usan el mismo formato:

```json
{
  "error": "VALIDATION_ERROR",
  "message": "La petición contiene campos no válidos",
  "details": [
    {
      "field": "nombre",
      "reason": "El nombre es obligatorio"
    }
  ],
  "endpoint": "/api/productos",
  "timestamp": "2026-10-31T15:04:05Z"
}
```

- `details` aparece en errores de Bean Validation, tipo de parámetro y parámetro obligatorio ausente
  (`MethodArgumentNotValidException`, `MethodArgumentTypeMismatchException`, `MissingServletRequestParameterException`).
- `endpoint` contiene la URI de la petición; `timestamp` es un `Instant` en UTC generado con el `Clock` de la aplicación.
- `ErrorCode` es la fuente de verdad de estado, código y mensaje por defecto. Cada módulo aporta una `ErrorPolicy` y
  `ErrorPolicyResolver` las aplica en orden; si ninguna reconoce la excepción, se responde `500 INTERNAL_ERROR` con este
  mismo contrato. Los errores de seguridad (401 y 403) y la auditoría consultan el mismo catálogo.

## 2. Códigos de error

| HTTP | Código `error`             | Excepción / origen                                                          | Cuándo ocurre                                                                    |
|------|----------------------------|-----------------------------------------------------------------------------|----------------------------------------------------------------------------------|
| 400  | `VALIDATION_ERROR`         | `MethodArgumentNotValidException`                                           | Falla una anotación de Bean Validation en el body (incluye `details` por campo)  |
| 400  | `VALIDATION_ERROR`         | `MethodArgumentTypeMismatchException`                                       | Parámetro de URL o path con formato inválido (fecha, número, enum `tipo`/`granularity`) |
| 400  | `VALIDATION_ERROR`         | `HttpMessageNotReadableException`                                           | Body JSON malformado o ilegible                                                  |
| 400  | `VALIDATION_ERROR`         | `MissingServletRequestParameterException`                                   | Falta un parámetro obligatorio de consulta (incluye `details`)                    |
| 400  | `VALIDATION_ERROR`         | `IllegalArgumentException`                                                  | Regla de negocio incumplida en un servicio                                       |
| 400  | `INVALID_ROLE`             | `InvalidRoleException`                                                      | Rol inexistente, intento de registrar/promover a `ADMIN` o de modificar la cuenta `ADMIN` semilla |
| 400  | `PASSWORD_ACTUAL_INVALIDA` | `PasswordActualIncorrectaException`                                         | Contraseña actual incorrecta en `/api/auth/cambiar-password` (no cierra la sesión) |
| 401  | `INVALID_CREDENTIALS`      | `InvalidCredentialsException`                                               | Usuario o contraseña incorrectos en `/api/auth/login`                            |
| 401  | `UNAUTHORIZED`             | `TokenAuthenticationEntryPoint`                                             | Petición a endpoint protegido sin cabecera `Authorization: Bearer`               |
| 401  | `TOKEN_EXPIRED`            | `JwtAuthFilter` (`ExpiredJwtException`)                                     | Token expirado                                                                   |
| 401  | `TOKEN_INVALID`            | `JwtAuthFilter` (`JwtException`, `IllegalArgumentException`, usuario no encontrado) | Token malformado, firma inválida o usuario del `sub` inexistente         |
| 401  | `ACCOUNT_DISABLED`         | `JwtAuthFilter` (`usuario.isEnabled() == false`)                            | Usuario inactivo con token válido                                                |
| 403  | `FORBIDDEN`                | `accessDeniedHandler` de `SecurityConfig`                                   | Rol sin permiso: regla de `SecurityConfig` (incluye `ADMIN` en endpoints de consulta y `MECANICO` en dashboard/reportes) o `@PreAuthorize` |
| 403  | `CAMBIO_PASSWORD_PENDIENTE`| `JwtAuthFilter` (`cambioPasswordPendiente == true`)                          | Cuenta con cambio de contraseña obligatorio pendiente; solo se permite `/api/auth/cambiar-password` |
| 404  | `NOT_FOUND`                | `ProductoNotFoundException`                                                 | Producto inexistente (o inactivo, en operaciones que exigen producto activo)     |
| 404  | `NOT_FOUND`                | `UsuarioNotFoundException`                                                  | Usuario inexistente en los endpoints de mantenimiento                            |
| 404  | `NOT_FOUND`                | `NoResourceFoundException`                                                  | Ruta inexistente (con token válido; sin token responde 401)                      |
| 409  | `USER_ALREADY_EXISTS`      | `UserAlreadyExistsException`                                                | Username ya registrado                                                           |
| 409  | `ULTIMO_ADMIN_ACTIVO`      | `UltimoAdminActivoException`                                                | Intento de desactivar o cambiar el rol del último `ADMIN` activo                 |
| 409  | `DUPLICATE_RESOURCE`       | `DuplicateResourceException`, `ConflictoIdempotenciaException`               | Categoría/RUC repetidos, o `Idempotency-Key` reutilizada con un body distinto (huella SHA-256) |
| 409  | `DATA_INTEGRITY_VIOLATION` | `DataIntegrityViolationException`                                           | Violación de restricción de base de datos                                        |
| 409  | `STOCK_INSUFICIENTE`       | `StockInsuficienteException`                                                | Consumo o descuento que dejaría el stock negativo                                |
| 405  | `METHOD_NOT_ALLOWED`       | `HttpRequestMethodNotSupportedException`                                    | Método HTTP no soportado para la ruta (incluye cabecera `Allow`)                 |
| 415  | `UNSUPPORTED_MEDIA_TYPE`   | `HttpMediaTypeNotSupportedException`                                        | `Content-Type` no soportado en un endpoint con body (incluye cabecera `Accept`)  |
| 429  | `RATE_LIMIT_EXCEEDED`      | `LoginRateLimitFilter` / `UsuarioRateLimitFilter`                           | Se superó el límite de login por IP o username, o el límite de peticiones por usuario. Incluye `Retry-After` en segundos |
| 500  | `INTERNAL_ERROR`           | Cualquier otra excepción                                                    | Error interno no previsto (fallback del catálogo)                                |

Notas:

- Un `ProductoNotFoundException` con producto inactivo se lanza en `entrada`, `ajuste` (búsqueda con `activo = true`).
  `GET /api/monitoreo/existencias` solo lista productos activos: los inactivos simplemente no aparecen, no generan error.
- En login, cualquier `AuthenticationException` de Spring (incluida cuenta deshabilitada) se convierte en
  `401 INVALID_CREDENTIALS`. `ACCOUNT_DISABLED` solo se emite desde el filtro JWT.
- Los errores de seguridad (401 y 403) y los de limitación (429) los escribe `ErrorResponseWriter` con el mismo contrato.
  El 429 incluye la cabecera `Retry-After` con los segundos que faltan para que se renueve la ventana.
- Los rechazos por limitación se publican como eventos de seguridad y se registran en el log; no generan asientos en la
  auditoría de operaciones. `/actuator/health` y `/error` están excluidos del conteo.
- `AuditoriaResultadoResolver` ya no tiene un mapa propio: 405 y 415 se registran como `METHOD_NOT_ALLOWED` y
  `UNSUPPORTED_MEDIA_TYPE` (antes se registraban como `VALIDATION_ERROR`). Una excepción no reconocida se registra con
  `HTTP_<estado>` cuando la respuesta no es 500.
- Si dos peticiones concurrentes crean el mismo código de producto, la restricción única de base de datos puede saltar
  antes que la validación del servicio y la respuesta sería `409 DATA_INTEGRITY_VIOLATION` en lugar de
  `409 DUPLICATE_RESOURCE`.

## 3. Producto, categoría y proveedor: cuándo es 400, 404 o 409

La misma situación se reporta distinto según el endpoint. Esta tabla coincide con `CATALOGO_ENDPOINTS.md` y con
`REGLAS_DE_NEGOCIO.md`, `VALIDACIONES.md` (RN101, RN102, RN105, RN202, RN206, RN209, RN212).

| Situación                                        | Endpoint                                                                                                  | Respuesta                 |
|--------------------------------------------------|-----------------------------------------------------------------------------------------------------------|---------------------------|
| Producto inexistente                             | `PUT /api/productos/{id}`, `PUT /api/productos/{id}/stock-minimo`, `PATCH /api/productos/{id}/status` | 404 `NOT_FOUND`           |
| Producto inexistente o inactivo                  | `POST /api/movimientos/entrada`, `POST /api/movimientos/ajuste`                                           | 404 `NOT_FOUND`           |
| Producto inexistente o inactivo                  | `POST /api/consumos`                                                                                      | 400 `VALIDATION_ERROR`    |
| Categoría o proveedor inexistente o inactivo     | `POST /api/productos`, `PUT /api/productos/{id}`                                                          | 400 `VALIDATION_ERROR`    |
| Proveedor inexistente o inactivo                 | `POST /api/movimientos/entrada`                                                                           | 400 `VALIDATION_ERROR`    |
| Categoría o proveedor inactivo al reactivar     | `PATCH /api/productos/{id}/status` con `activo=true`                                                      | 400 `VALIDATION_ERROR`    |
| Categoría/proveedor con productos activos       | `PATCH /api/categorias/{id}/status`, `PATCH /api/proveedores/{id}/status` con `activo=false`              | 400 `VALIDATION_ERROR`    |
| Categoría o proveedor inexistente               | `PATCH /api/categorias/{id}/status`, `PATCH /api/proveedores/{id}/status`                                 | 404 `NOT_FOUND`           |
| Código de producto duplicado                     | `POST /api/productos`, `PUT /api/productos/{id}`                                                          | 409 `DUPLICATE_RESOURCE`  |
| Nombre de categoría o RUC de proveedor duplicado | `POST /api/categorias`, `POST /api/proveedores`                                                           | 409 `DUPLICATE_RESOURCE`  |
| Username duplicado                               | `POST /api/auth/register`                                                                                 | 409 `USER_ALREADY_EXISTS` |

Los cuatro endpoints por `id` (`PUT /api/productos/{id}`, `PUT /api/productos/{id}/stock-minimo`, `PATCH desactivar`, `PATCH activar`) buscan el producto sin filtrar
por `activo`, por eso un producto inactivo no devuelve 404 en ellos.
