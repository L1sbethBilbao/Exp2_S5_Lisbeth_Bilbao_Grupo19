package com.minimarket.security.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AccountLockedExceptionTest {

    @Test
    void mensajePorDefecto() {
        assertThat(new AccountLockedException().getMessage())
                .contains("bloqueada");
    }
}
