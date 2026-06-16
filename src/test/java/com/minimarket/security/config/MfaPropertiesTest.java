package com.minimarket.security.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MfaPropertiesTest {

    @Autowired
    private MfaProperties mfaProperties;

    @Test
    void cargaValoresDesdeApplicationProperties() {
        assertThat(mfaProperties.getIssuer()).isEqualTo("MiniMarketPlus");
        assertThat(mfaProperties.getTokenExpirationMs()).isEqualTo(300_000L);
    }
}
