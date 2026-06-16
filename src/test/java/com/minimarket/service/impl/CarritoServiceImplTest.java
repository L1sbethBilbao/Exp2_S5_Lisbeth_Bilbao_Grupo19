package com.minimarket.service.impl;

import com.minimarket.entity.Carrito;
import com.minimarket.repository.CarritoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarritoServiceImplTest {

    @Mock
    private CarritoRepository carritoRepository;

    @InjectMocks
    private CarritoServiceImpl carritoService;

    @Test
    void findAll_retornaLista() {
        Carrito carrito = new Carrito();
        when(carritoRepository.findAll()).thenReturn(List.of(carrito));

        assertThat(carritoService.findAll()).containsExactly(carrito);
    }

    @Test
    void findById_existe_retornaCarrito() {
        Carrito carrito = new Carrito();
        when(carritoRepository.findById(1L)).thenReturn(Optional.of(carrito));

        assertThat(carritoService.findById(1L)).isSameAs(carrito);
    }

    @Test
    void findById_noExiste_retornaNull() {
        when(carritoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(carritoService.findById(99L)).isNull();
    }

    @Test
    void save_guardaCarrito() {
        Carrito carrito = new Carrito();
        when(carritoRepository.save(carrito)).thenReturn(carrito);

        assertThat(carritoService.save(carrito)).isSameAs(carrito);
    }

    @Test
    void deleteById_invocaRepositorio() {
        carritoService.deleteById(3L);

        verify(carritoRepository).deleteById(3L);
    }

    @Test
    void findByUsuarioId_retornaItems() {
        Carrito carrito = new Carrito();
        when(carritoRepository.findByUsuarioId(5L)).thenReturn(List.of(carrito));

        assertThat(carritoService.findByUsuarioId(5L)).containsExactly(carrito);
    }
}
