# MiniMarket Plus — Backend Semana 3

Backend REST de **MiniMarket Plus** con Spring Boot 3, Spring Security, JWT stateless, RBAC, sanitización XSS, monitoreo de actividad sospechosa y protección contra fuerza bruta.

## Requisitos

- Java 17+
- Maven 3.9+
- PowerShell (para script de pruebas secuenciales)

## Ejecución

```powershell
cd Exp2_S4_lisbeth_bilbao_Grupo19
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

## Usuarios demo

| Usuario    | Contraseña   | Rol (negocio)   | Authority Spring |
|------------|--------------|-----------------|------------------|
| cliente1   | cliente123   | Cliente         | ROLE_CLIENTE     |
| empleado1  | empleado123  | Empleado        | ROLE_EMPLEADO    |
| gerente1   | gerente123   | Administrador   | ROLE_GERENTE     |

## Estructura del proyecto

```
src/main/java/com/minimarket/
├── config/              # DataInitializer (roles, usuarios, catálogo demo)
├── controller/          # REST controllers con @PreAuthorize
├── dto/                 # DTOs request/response (sin exponer entidades)
├── entity/              # Entidades JPA
├── exception/           # GlobalExceptionHandler
├── mapper/              # MapStruct
├── security/
│   ├── config/          # ConfigSpringSecurity, JwtProperties, monitor
│   ├── filter/          # JwtAuthenticationFilter, AuthRateLimitFilter
│   ├── handler/         # 401/403 JSON
│   ├── listener/        # Bloqueo de cuenta en BD
│   ├── model/           # CustomUserDetails, LoginRequest
│   ├── monitor/         # SuspiciousActivityService
│   └── util/            # JwtUtil
└── util/                # InputSanitizer (Jsoup XSS)
```

## Seguridad implementada (Semana 3)

- **JWT stateless** (JJWT 0.12.6, HMAC-SHA256)
- **RBAC** dual: reglas en `ConfigSpringSecurity` + `@PreAuthorize`
- **XSS**: Jsoup 1.22.2 en entrada y salida (`InputSanitizer`)
- **SQL Injection**: JPA parametrizado, sin consultas concatenadas
- **CSRF**: deshabilitado (API REST con Bearer token)
- **Fuerza bruta**: bloqueo persistente en BD + `SuspiciousActivityService`
- **DTOs + @Valid**: reducción de superficie de ataque

## Endpoints públicos

- `POST /api/auth/login`, `POST /api/auth/register`
- `GET /api/productos/**`, `GET /api/categorias/**`
- `GET /public/**`, `/h2-console/**`

## Pruebas

```powershell
# Tests unitarios e integración
.\mvnw.cmd test

# Prueba secuencial API (app en ejecución)
powershell -ExecutionPolicy Bypass -File test-secuencial.ps1
```

Colección Postman: `postman/evidencia_collection.json`

## Documentación de entrega

- Informe técnico: `../informe_de_semana_3.txt`
- Plan de acción: `../plan_accion_semana_3.txt`

## Dependencias clave (pom.xml)

| Dependencia | Uso |
|-------------|-----|
| spring-boot-starter-security | Framework de seguridad |
| jjwt 0.12.6 | Tokens JWT |
| jsoup 1.22.2 | Sanitización XSS |
| spring-boot-starter-validation | @Valid en DTOs |
| mapstruct | Mapeo entidad ↔ DTO |
| bucket4j | Rate limiting auth |
| totp | MFA gerente |

## Nota de producción

Cambiar `jwt.secret` por variable de entorno. No commitear secretos reales.
