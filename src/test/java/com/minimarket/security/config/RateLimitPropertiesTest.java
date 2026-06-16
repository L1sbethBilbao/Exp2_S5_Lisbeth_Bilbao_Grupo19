package com.minimarket.security.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RateLimitPropertiesTest {

    @Autowired
    private RateLimitProperties rateLimitProperties;

    @Test
    void cargaValoresDesdeApplicationProperties() {
        assertThat(rateLimitProperties.getAuthPerMinute()).isEqualTo(30);
    }
}
