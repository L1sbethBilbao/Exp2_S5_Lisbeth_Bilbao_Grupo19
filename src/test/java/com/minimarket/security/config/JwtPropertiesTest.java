package com.minimarket.security.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class JwtPropertiesTest {

    @Autowired
    private JwtProperties jwtProperties;

    @Test
    void cargaValoresDesdeApplicationProperties() {
        assertThat(jwtProperties.getSecret()).isNotBlank();
        assertThat(jwtProperties.getAccessExpiration()).isEqualTo(900_000L);
        assertThat(jwtProperties.getRefreshExpiration()).isEqualTo(604_800_000L);
    }

    @Test
    void getAccessExpiration_usaExpirationSiAccessEsCero() {
        JwtProperties props = new JwtProperties();
        props.setExpiration(120_000L);
        props.setAccessExpiration(0L);

        assertThat(props.getAccessExpiration()).isEqualTo(120_000L);
    }

    @Test
    void getExpiration_devuelveValorConfigurado() {
        JwtProperties props = new JwtProperties();
        props.setExpiration(180_000L);

        assertThat(props.getExpiration()).isEqualTo(180_000L);
    }
}
