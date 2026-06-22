# Guía de pruebas secuenciales — Semana 3 + 4 + 5 MiniMarket

**Estado:** `test-secuencial.ps1` (40 pasos) + `evidencia_collection.json` (BLOQUES A, B-Auth, B, D, V, E, F, C).

## Requisitos previos

1. Iniciar la aplicación:
   ```powershell
   cd Exp2_S5_Lisbeth_bilbao_Grupo_19
   .\mvnw.cmd spring-boot:run
   ```
2. Esperar `Started MinimarketApplication` en consola.

## Usuarios demo

| Usuario    | Contraseña   | Rol      |
|-----------|--------------|----------|
| cliente1  | cliente123   | CLIENTE  |
| empleado1 | empleado123  | EMPLEADO |
| gerente1  | gerente123   | GERENTE  |

---

## Script automatizado (40 pasos)

```powershell
powershell -ExecutionPolicy Bypass -File test-secuencial.ps1
```

**Resultado esperado:** `Pasaron: 40 / 40 | Fallaron: 0`

| Rango | Bloque | Contenido |
|-------|--------|-----------|
| 1–21  | A      | RBAC/JWT core (Semana 3) |
| 22–24 | B-Auth | Refresh → logout → refresh inválido 401 |
| 25–27 | V      | Validaciones DTO → HTTP 400 |
| 28–31 | E      | Ventas S4: stock OK, total, sin stock 409, usuario 409 |
| 32    | GAP    | CSP sin `unsafe-inline` |
| 33–40 | F      | Carrito e Inventario S5: stock, relaciones, Entrada/Salida |

---

## Colección Postman — bloques

| Bloque | Cuándo ejecutar | Contenido |
|--------|-----------------|-----------|
| **A** | Primero | 21 pruebas RBAC/JWT |
| **B-Auth** | Tras A04 (login cliente) | Refresh tokens Semana 4 |
| **B** | Tras A (token gerente) | GAP 005–012, headers OWASP |
| **D** | Tras A08 (token empleado) | XSS, SQLi, CSRF |
| **V** | Tras A | Validaciones DTO 400 |
| **E** | Tras A | Ventas: stock, total, errores |
| **C** | **AL FINAL** | Brute force (bloquea usuario prueba) |

Variable `baseUrl` = `http://localhost:8080`.

---

## Evidencia JaCoCo

```powershell
.\mvnw.cmd verify
# Reporte: target/site/jacoco/index.html
```

Cobertura objetivo: ≥90% en `com.minimarket.service.impl` (verify incluye regla JaCoCo).
