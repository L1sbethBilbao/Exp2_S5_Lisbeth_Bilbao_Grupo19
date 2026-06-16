package com.minimarket.security.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class LoginAttemptPropertiesTest {

    @Autowired
    private LoginAttemptProperties loginAttemptProperties;

    @Test
    void cargaValoresDesdeApplicationProperties() {
        assertThat(loginAttemptProperties.getMaxAttempts()).isEqualTo(5);
        assertThat(loginAttemptProperties.getLockMinutes()).isEqualTo(15);
    }
}
