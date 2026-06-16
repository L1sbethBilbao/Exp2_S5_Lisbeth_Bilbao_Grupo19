package com.minimarket.controller;

import com.minimarket.dto.carrito.CarritoRequestDTO;
import com.minimarket.dto.carrito.CarritoResponseDTO;
import com.minimarket.entity.Carrito;
import com.minimarket.mapper.CarritoMapper;
import com.minimarket.service.CarritoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarritoControllerTest {

    @Mock
    private CarritoService carritoService;

    @Mock
    private CarritoMapper carritoMapper;

    @InjectMocks
    private CarritoController carritoController;

    @Test
    void listarCarrito_retornaListaMapeada() {
        List<Carrito> items = List.of(new Carrito());
        List<CarritoResponseDTO> dtos = List.of(new CarritoResponseDTO());
        when(carritoService.findAll()).thenReturn(items);
        when(carritoMapper.toResponseList(items)).thenReturn(dtos);

        assertThat(carritoController.listarCarrito()).isSameAs(dtos);
    }

    @Test
    void obtenerCarritoPorId_existe_retornaOk() {
        Carrito carrito = new Carrito();
        CarritoResponseDTO dto = new CarritoResponseDTO();
        when(carritoService.findById(1L)).thenReturn(carrito);
        when(carritoMapper.toResponse(carrito)).thenReturn(dto);

        ResponseEntity<CarritoResponseDTO> response = carritoController.obtenerCarritoPorId(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dto);
    }

    @Test
    void obtenerCarritoPorId_noExiste_retorna404() {
        when(carritoService.findById(99L)).thenReturn(null);

        ResponseEntity<CarritoResponseDTO> response = carritoController.obtenerCarritoPorId(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void agregarProductoAlCarrito_retornaDto() {
        CarritoRequestDTO request = new CarritoRequestDTO();
        Carrito entity = new Carrito();
        Carrito saved = new Carrito();
        CarritoResponseDTO dto = new CarritoResponseDTO();
        when(carritoMapper.toEntity(request)).thenReturn(entity);
        when(carritoService.save(entity)).thenReturn(saved);
        when(carritoMapper.toResponse(saved)).thenReturn(dto);

        assertThat(carritoController.agregarProductoAlCarrito(request)).isSameAs(dto);
    }

    @Test
    void actualizarCarrito_existe_retornaOk() {
        CarritoRequestDTO request = new CarritoRequestDTO();
        Carrito saved = new Carrito();
        CarritoResponseDTO dto = new CarritoResponseDTO();
        when(carritoService.findById(1L)).thenReturn(new Carrito());
        when(carritoMapper.toEntity(request)).thenReturn(new Carrito());
        when(carritoService.save(any(Carrito.class))).thenReturn(saved);
        when(carritoMapper.toResponse(saved)).thenReturn(dto);

        ResponseEntity<CarritoResponseDTO> response = carritoController.actualizarCarrito(1L, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dto);
        assertThat(request.getId()).isEqualTo(1L);
    }

    @Test
    void actualizarCarrito_noExiste_retorna404() {
        when(carritoService.findById(99L)).thenReturn(null);

        ResponseEntity<CarritoResponseDTO> response =
                carritoController.actualizarCarrito(99L, new CarritoRequestDTO());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void eliminarProductoDelCarrito_existe_retorna204() {
        when(carritoService.findById(1L)).thenReturn(new Carrito());

        ResponseEntity<Void> response = carritoController.eliminarProductoDelCarrito(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(carritoService).deleteById(1L);
    }

    @Test
    void eliminarProductoDelCarrito_noExiste_retorna404() {
        when(carritoService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> response = carritoController.eliminarProductoDelCarrito(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
