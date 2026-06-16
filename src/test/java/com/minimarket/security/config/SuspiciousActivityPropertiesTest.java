package com.minimarket.security.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SuspiciousActivityPropertiesTest {

    @Autowired
    private SuspiciousActivityProperties suspiciousActivityProperties;

    @Test
    void cargaValoresDesdeApplicationProperties() {
        assertThat(suspiciousActivityProperties.getFailedLoginThreshold()).isEqualTo(5);
        assertThat(suspiciousActivityProperties.getRequestThreshold()).isEqualTo(200);
        assertThat(suspiciousActivityProperties.getWindowMinutes()).isEqualTo(15);
    }

    @Test
    void getWindowMs_convierteMinutosAMilisegundos() {
        SuspiciousActivityProperties props = new SuspiciousActivityProperties();
        props.setWindowMinutes(10);

        assertThat(props.getWindowMs()).isEqualTo(600_000L);
    }
}
