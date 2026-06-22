package com.minimarket.security.config;

import com.minimarket.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ConfigSpringSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void resetDemoUsers() {
        for (String username : new String[]{"cliente1", "empleado1", "gerente1"}) {
            usuarioRepository.findByUsername(username).ifPresent(u -> {
                u.setFailedLoginAttempts(0);
                u.setAccountLocked(false);
                u.setLockedUntil(null);
                usuarioRepository.save(u);
            });
        }
    }

    @Test
    @DisplayName("GIVEN Default Context WHEN Public Endpoint THEN Incluye Headers Owasp")
    void givenDefaultContext_whenPublicEndpoint_thenIncluyeHeadersOwasp() throws Exception {
        mockMvc.perform(get("/public/hola"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy",
                        "default-src 'self'; script-src 'self'; frame-ancestors 'none'; object-src 'none'; base-uri 'self'"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    @DisplayName("GIVEN Default Context WHEN Productos Sin Token THEN Retorna200")
    void givenDefaultContext_whenProductosSinToken_thenRetorna200() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    @DisplayName("GIVEN Default Context WHEN Inventario Con Cliente THEN Retorna403")
    void givenDefaultContext_whenInventarioConCliente_thenRetorna403() throws Exception {
        mockMvc.perform(get("/api/inventario"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "GERENTE")
    @DisplayName("GIVEN Default Context WHEN Usuarios Con Gerente THEN Retorna200")
    void givenDefaultContext_whenUsuariosConGerente_thenRetorna200() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GIVEN Default Context WHEN Login Credenciales Invalidas THEN Retorna401")
    void givenDefaultContext_whenLoginCredencialesInvalidas_thenRetorna401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"cliente1\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GIVEN Default Context WHEN Login Sql Injection THEN Retorna401")
    void givenDefaultContext_whenLoginSqlInjection_thenRetorna401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"' OR '1'='1'--\",\"password\":\"x\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "EMPLEADO")
    @DisplayName("GIVEN Default Context WHEN Crear Producto Con Xss THEN Sanitiza Descripcion")
    void givenDefaultContext_whenCrearProductoConXss_thenSanitizaDescripcion() throws Exception {
        String payload = """
                {
                  "nombre": "Producto XSS",
                  "precio": 1000,
                  "stock": 5,
                  "descripcion": "Texto <script>alert('xss')</script> seguro",
                  "categoria": { "id": 1 }
                }
                """;
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Texto seguro"));
    }
}
