package com.minimarket.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class HolaMundoControllerTest {

    @InjectMocks
    private HolaMundoController holaMundoController;

    @Test
    void holaMundo_retornaSaludo() {
        assertThat(holaMundoController.holaMundo()).isEqualTo("¡Hola Mundo!");
    }
}
