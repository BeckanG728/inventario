# Políticas de seguridad — Sistema de Gestión de Inventario

Este documento distingue las **decisiones de política** (responsabilidades del negocio, autenticación, autorización,
roles, permisos y credenciales) de los **mecanismos técnicos** que las implementan. Los detalles de configuración
técnica se completan en [CONFIGURACION_TECNICA.md](CONFIGURACION_TECNICA.md); los contratos de acceso de cada endpoint
se mantienen en [CATALOGO_ENDPOINTS.md](CATALOGO_ENDPOINTS.md).

## 1. Roles y responsabilidades

| Rol | Responsabilidad | Restricciones |
|-----|-----------------|---------------|
| `ADMIN` | Usuario semilla del sistema. Registra usuarios. | No accede a endpoints de negocio (catálogo, productos, inventario, alertas, dashboard, reportes ni estadísticas). No puede asignarse mediante el registro. |
| `JEFE_TALLER` | Administra el catálogo de productos, categorías y proveedores; registra entradas y ajustes; también puede registrar consumos. | No puede acceder a operaciones de otros roles que no le correspondan; su acceso se limita a lo definido en la matriz. |
| `MECANICO` | Registra consumos y consulta productos, existencias y alertas. | No modifica el catálogo ni el stock directamente; no accede a dashboard, reportes ni estadísticas. |

La responsabilidad operativa de `RN107` (solo el Jefe de Taller administra el catálogo) pertenece al dominio y se
documenta en [REGLAS_DE_NEGOCIO.md](REGLAS_DE_NEGOCIO.md). Las reglas `RN201`, `RN204` y `RN209` también definen
responsabilidades operativas dentro de sus módulos.

## 2. Autenticación

### 2.1 Inicio de sesión

- El usuario se autentica con `username` y `password` en `POST /api/auth/login`.
- Si las credenciales son incorrectas, la respuesta es `401 INVALID_CREDENTIALS`.
- La autenticación exitosa emite un token JWT y devuelve el tipo `Bearer`, el tiempo de expiración en segundos, el
  identificador del usuario y su rol.
- Las sesiones son sin estado: no se mantiene sesión de servidor entre peticiones.

### 2.2 Uso del token

- Las peticiones a endpoints protegidos deben incluir la cabecera `Authorization: Bearer <token>`.
- La ausencia de token en un endpoint protegido produce `401 UNAUTHORIZED`.
- Un token expirado produce `401 TOKEN_EXPIRED`.
- Un token malformado, con firma inválida o cuyo usuario no existe produce `401 TOKEN_INVALID`.
- Un token válido asociado a un usuario inactivo produce `401 ACCOUNT_DISABLED`.
- El rol efectivo se obtiene de la base de datos a partir del usuario del token; el valor del claim `role` no se usa
  como autoridad para las decisiones de acceso.

## 3. Autorización

### 3.1 Decisiones de política

- Solo `ADMIN` puede registrar usuarios (`RN110`).
- El rol asignado en el registro es obligatorio y solo puede ser `JEFE_TALLER` o `MECANICO`; `ADMIN` es un usuario
  semilla y no se asigna por registro (`RN111`).
- Solo `JEFE_TALLER` administra productos, categorías y proveedores (`RN107`).
- Solo `JEFE_TALLER` registra entradas y ajustes de inventario (`RN201`, `RN209`).
- `JEFE_TALLER` y `MECANICO` pueden registrar consumos (`RN204`).
- `ADMIN` registra usuarios y consulta la auditoría, pero no accede a endpoints de negocio (`RN117`).
- `GET /api/productos` y `GET /api/monitoreo/existencias` están disponibles para `JEFE_TALLER` y `MECANICO`;
  `ADMIN` no accede.
- `GET /api/dashboard`, `GET /api/reportes/**` (incluidas las exportaciones) y `GET /api/estadisticas` están
  disponibles solo para `JEFE_TALLER`; `ADMIN` y `MECANICO` no acceden.
- `GET /api/auditoria` es de solo lectura y está disponible solo para `ADMIN`.
- Toda petición a un endpoint protegido sin autenticación o con un rol sin permiso se rechaza con `401` o
  `403 FORBIDDEN`, respectivamente.
- El login se limita por IP y por username antes de validar el token; el resto de peticiones autenticadas se limita por
  el usuario cargado desde la base de datos. Al superar un límite se responde `429 RATE_LIMIT_EXCEEDED` con
  `Retry-After`. Los rechazos se registran como eventos de seguridad en el log, no como operaciones de negocio.

### 3.2 Matriz de acceso por grupo de endpoints

| Grupo | Endpoints | `ADMIN` | `JEFE_TALLER` | `MECANICO` | Público |
|-------|-----------|:-------:|:-------------:|:---------:|:-------:|
| Registro de usuarios | `POST /api/auth/register` | ✅ | ❌ | ❌ | — |
| Gestión de usuarios | `GET /api/usuarios`, `GET /api/usuarios/{id}`, `PUT /api/usuarios/{id}`, `PATCH /api/usuarios/{id}/password` | ✅ | ❌ | ❌ | — |
| Inicio de sesión | `POST /api/auth/login` | — | — | — | ✅ |
| Auditoría | `GET /api/auditoria` | ✅ | ❌ | ❌ | — |
| Catálogo | `POST /api/categorias`, `POST /api/proveedores` | ❌ | ✅ | ❌ | — |
| Estado del catálogo | `PATCH /api/productos/{id}/status`, `PATCH /api/categorias/{id}/status`, `PATCH /api/proveedores/{id}/status` | ❌ | ✅ | ❌ | — |
| Productos (escritura) | `POST /api/productos`, `PUT /api/productos/**`, `PATCH /api/productos/**` | ❌ | ✅ | ❌ | — |
| Productos (consulta) | `GET /api/productos` | ❌ | ✅ | ✅ | — |
| Existencias | `GET /api/monitoreo/existencias` | ❌ | ✅ | ✅ | — |
| Combobox de filtros | `GET /api/categorias/activos`, `GET /api/proveedores/activos` | ❌ | ✅ | ✅ | — |
| Unidades | `GET /api/unidades`, `GET /api/categorias/{id}/unidades` | ✅ | ✅ | ✅ | — |
| Entradas y ajustes | `POST /api/movimientos/entrada`, `POST /api/movimientos/ajuste` | ❌ | ✅ | ❌ | — |
| Consumos | `POST /api/consumos` | ❌ | ✅ | ✅ | — |
| Dashboard | `GET /api/dashboard` | ❌ | ✅ | ❌ | — |
| Reportes y exportaciones | `GET /api/reportes/**` | ❌ | ✅ | ❌ | — |
| Estadísticas | `GET /api/estadisticas` | ❌ | ✅ | ❌ | — |
| Infraestructura | `GET /actuator/health`, `GET /actuator/info` | — | — | — | ✅ |

La matriz completa por endpoint, con los códigos de respuesta y ejemplos, está en
[CATALOGO_ENDPOINTS.md](CATALOGO_ENDPOINTS.md). Cualquier diferencia entre esta matriz y el contrato de endpoints se
resuelve a favor del contrato.

## 4. Gestión de usuarios y credenciales

- `ADMIN` es un usuario semilla creado al arrancar la aplicación a partir de las variables de entorno
  `ADMIN_USERNAME` y `ADMIN_PASSWORD`; no se crea mediante el endpoint de registro. Debe cambiar la contraseña en su
  primer acceso (`cambioPasswordPendiente=true`); hasta entonces solo puede usar `/api/auth/login` y
  `/api/auth/cambiar-password`. Es el único ADMIN: no se registra, no se desactiva y no se reemplaza; solo puede
  cambiar su contraseña (`PUT /api/usuarios/{id}` lo rechaza para esta cuenta).
- El registro de usuarios y la gestión del catálogo de usuarios están reservados a `ADMIN`.
- El servidor impone `cambioPasswordPendiente=true` en el registro y en cada reset de contraseña, independientemente
  del valor que envíe el cliente. Cambiar o resetear la contraseña incrementa `versionSesion`, por lo que los JWT
  emitidos antes dejan de ser válidos.
- El `username` es único (`RN112`).
- La contraseña debe tener entre 8 y 64 caracteres, una mayúscula y un número (`RN113`). Se almacena con un algoritmo
  de hash, nunca en texto plano. El límite superior evita costes desproporcionados de BCrypt; las cuentas creadas antes
  del límite pueden seguir iniciando sesión porque el login no aplica esa cota.
- El rol debe ser `JEFE_TALLER` o `MECANICO` (`RN111`), tanto en el registro como en la actualización de usuarios.
- Las restricciones de formato, longitud y unicidad se detallan en [VALIDACIONES.md](VALIDACIONES.md).

## 5. Endpoints públicos

Los únicos endpoints que no exigen autenticación son:

- `POST /api/auth/login`
- `GET /actuator/health`
- `GET /actuator/info`
- `/error`

El resto de endpoints exige autenticación y, cuando corresponde, un rol determinado.

## 6. Mecanismos técnicos de implementación

Esta sección conserva la trazabilidad con el código; no introduce nuevas políticas.

| Mecanismo | Implementación | Propósito |
|-----------|----------------|-----------|
| Cadena de filtros y autenticación | `SecurityConfig` | Define endpoints públicos (`/api/auth/login`, actuator, `/error`), exige autenticación para el resto, y configura sesiones sin estado, CSRF, CORS y manejadores de error 401/403. No contiene reglas por rol. |
| Autorización a nivel de endpoint | `@PreAuthorize` en todos los controladores | Es la única fuente de decisiones por rol: `ADMIN` en usuarios/auditoría/registro, `JEFE_TALLER` en catálogo/movimientos/reportes, y `JEFE_TALLER` + `MECANICO` en productos, existencias, alertas, combobox y consumos. |
| Autenticación de usuarios | `DaoAuthenticationProvider`, `UsuarioDetailsService`, `BCryptPasswordEncoder` | Valida credenciales y aplica hash de contraseña. |
| Emisión y validación de tokens | `JwtUtil`, `JwtAuthFilter`, `TokenAuthenticationEntryPoint`, `ErrorResponseWriter` | Genera el JWT, valida firma y expiración, carga el usuario desde la base de datos y escribe los errores de seguridad. |
| Carga de autoridades | `Usuario.getAuthorities()` a partir del rol almacenado | Garantiza que el rol efectivo sea el de la base de datos. |
| Usuario semilla | `AdminSeeder` | Crea el usuario `ADMIN` si no existe. |
| Auditoría de operaciones | `AuditoriaInterceptor`, `AuditoriaEventListener`, `AuditoriaController` | Registra operaciones que mutan estado y eventos de autenticación, sin persistir credenciales ni bodies, y expone la consulta solo a `ADMIN`. |
| Límite de login | `LoginRateLimitFilter`, `InMemoryRateLimitStore` | Cuenta intentos por IP y username antes de `JwtAuthFilter`; los usernames inválidos se agrupan en una clave acotada y el número de claves tiene techo con desbordamiento por familia. |
| Límite por usuario | `UsuarioRateLimitFilter` | Cuenta el resto de peticiones autenticadas después de `JwtAuthFilter`. |
| Allowlist CORS | `CorsConfig` | Solo `http://localhost:4200` y `https://www.tallermecanico.pe` (SPA servida por el proxy inverso basado en Caddy, que mapea el API en `https://tallermecanico.pe → 8080`); cualquier otra configuración impide el arranque. |
| Secreto JWT | `JwtProperties` | Rechaza secretos vacíos, cortos y valores de ejemplo en el arranque. |
| Estado de limitación | `RateLimitStore`, `InMemoryRateLimitStore` | Contadores en memoria sustituibles por un store compartido. |
| Rechazos por límite | `SeguridadRechazoEvent`, `SeguridadRechazoListener` | Registra los rechazos como eventos de seguridad sin persistirlos en la auditoría. |

La configuración del algoritmo, los claims, el secreto, la expiración y el arranque se documentan en
[CONFIGURACION_TECNICA.md](CONFIGURACION_TECNICA.md).

## 7. Verificación

Las políticas se contrastaron estáticamente con `SecurityConfig`, `JwtAuthFilter`, `JwtUtil`, `AuthServiceImpl`,
`AdminSeeder` y los controladores con `@PreAuthorize`. No se ejecutaron pruebas de runtime.
