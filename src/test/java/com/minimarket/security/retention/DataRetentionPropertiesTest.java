package com.minimarket.security.retention;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DataRetentionPropertiesTest {

    @Test
    void gettersYSetters_funcionanCorrectamente() {
        DataRetentionProperties properties = new DataRetentionProperties();

        properties.setEnabled(false);
        properties.setInactiveDays(30);
        properties.setCron("0 0 3 * * *");

        assertThat(properties.isEnabled()).isFalse();
        assertThat(properties.getInactiveDays()).isEqualTo(30);
        assertThat(properties.getCron()).isEqualTo("0 0 3 * * *");
    }

    @Test
    void valoresPorDefecto_estanConfigurados() {
        DataRetentionProperties properties = new DataRetentionProperties();

        assertThat(properties.isEnabled()).isTrue();
        assertThat(properties.getInactiveDays()).isEqualTo(90);
        assertThat(properties.getCron()).isEqualTo("0 0 2 * * *");
    }
}
