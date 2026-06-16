package com.minimarket.security.monitor;

import com.minimarket.security.config.SuspiciousActivityProperties;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuspiciousActivityServiceTest {

    @Mock
    private HttpServletRequest request;

    private SuspiciousActivityProperties properties;
    private SuspiciousActivityService service;

    @BeforeEach
    void setUp() {
        properties = new SuspiciousActivityProperties();
        properties.setFailedLoginThreshold(2);
        properties.setRequestThreshold(3);
        properties.setWindowMinutes(15);
        service = new SuspiciousActivityService(properties);
    }

    @Test
    void clientIp_conXForwardedFor_usaPrimeraIp() {
        when(request.getHeader("X-Forwarded-For")).thenReturn("192.168.1.1, 10.0.0.1");

        assertThat(service.clientIp(request)).isEqualTo("192.168.1.1");
    }

    @Test
    void clientIp_sinXForwardedFor_usaRemoteAddr() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");

        assertThat(service.clientIp(request)).isEqualTo("127.0.0.1");
    }

    @Test
    void clientIp_xForwardedForVacio_usaRemoteAddr() {
        when(request.getHeader("X-Forwarded-For")).thenReturn("   ");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");

        assertThat(service.clientIp(request)).isEqualTo("127.0.0.1");
    }

    @Test
    void recordFailedLogin_conUsername_registraIntentos() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("10.0.0.1");

        service.recordFailedLogin(request, "cliente1");
        service.recordFailedLogin(request, "cliente1");

        assertThat(failedLoginCount("FAILED_LOGIN:cliente1@10.0.0.1")).isEqualTo(2);
    }

    @Test
    void recordFailedLogin_sinUsername_usaIpComoClave() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("10.0.0.2");

        service.recordFailedLogin(request, null);
        service.recordFailedLogin(request, "   ");

        assertThat(failedLoginCount("FAILED_LOGIN:10.0.0.2")).isEqualTo(2);
    }

    @Test
    void recordFailedLogin_eliminaRegistrosAntiguos() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("10.0.0.3");

        List<Long> stale = new ArrayList<>();
        stale.add(Instant.now().toEpochMilli() - properties.getWindowMs() - 1_000L);
        failedLoginMap().put("FAILED_LOGIN:cliente1@10.0.0.3", stale);

        service.recordFailedLogin(request, "cliente1");

        assertThat(failedLoginCount("FAILED_LOGIN:cliente1@10.0.0.3")).isEqualTo(1);
    }

    @Test
    void recordInvalidJwt_sinExcepcion_registraMotivoGenerico() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getRequestURI()).thenReturn("/api/productos");

        service.recordInvalidJwt(request, null);
    }

    @Test
    void recordInvalidJwt_conExcepcion_registraMensaje() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getRequestURI()).thenReturn("/api/productos");

        service.recordInvalidJwt(request, new RuntimeException("token expirado"));
    }

    @Test
    void recordRequest_alcanzaUmbral_registraAltaTasa() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("10.0.0.4");

        service.recordRequest(request);
        service.recordRequest(request);
        service.recordRequest(request);

        assertThat(requestCount("10.0.0.4")).isEqualTo(3);
    }

    @Test
    void recordRequest_cada50Peticiones_registraInfo() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("10.0.0.5");

        for (int i = 0; i < 50; i++) {
            service.recordRequest(request);
        }

        assertThat(requestCount("10.0.0.5")).isEqualTo(50);
    }

    @Test
    void recordRequest_eliminaRegistrosAntiguos() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("10.0.0.6");

        List<Long> stale = new ArrayList<>();
        stale.add(Instant.now().toEpochMilli() - properties.getWindowMs() - 1_000L);
        requestMap().put("10.0.0.6", stale);

        service.recordRequest(request);

        assertThat(requestCount("10.0.0.6")).isEqualTo(1);
    }

    @Test
    void recordUnauthorizedAccess_registraIntento() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getRequestURI()).thenReturn("/api/admin");

        service.recordUnauthorizedAccess(request, "/api/admin");
    }

    @Test
    void recordCrudOperation_registraOperacion() {
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getRequestURI()).thenReturn("/api/productos/1");

        service.recordCrudOperation(request, "DELETE", "/api/productos/1");
    }

    @SuppressWarnings("unchecked")
    private ConcurrentHashMap<String, List<Long>> failedLoginMap() {
        return (ConcurrentHashMap<String, List<Long>>) ReflectionTestUtils.getField(
                service, "failedLoginTimestamps");
    }

    @SuppressWarnings("unchecked")
    private ConcurrentHashMap<String, List<Long>> requestMap() {
        return (ConcurrentHashMap<String, List<Long>>) ReflectionTestUtils.getField(
                service, "requestTimestampsByIp");
    }

    private int failedLoginCount(String key) {
        List<Long> list = failedLoginMap().get(key);
        return list == null ? 0 : list.size();
    }

    private int requestCount(String ip) {
        List<Long> list = requestMap().get(ip);
        return list == null ? 0 : list.size();
    }
}
