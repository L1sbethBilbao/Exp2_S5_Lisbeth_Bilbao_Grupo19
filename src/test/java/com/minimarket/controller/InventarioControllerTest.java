package com.minimarket.controller;

import com.minimarket.dto.inventario.InventarioRequestDTO;
import com.minimarket.dto.inventario.InventarioResponseDTO;
import com.minimarket.entity.Inventario;
import com.minimarket.mapper.InventarioMapper;
import com.minimarket.service.InventarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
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
class InventarioControllerTest {

    @Mock
    private InventarioService inventarioService;

    @Mock
    private InventarioMapper inventarioMapper;

    @InjectMocks
    private InventarioController inventarioController;

    @Test
    @DisplayName("GIVEN Default Context WHEN Listar Movimientos De Inventario THEN Retorna Lista Mapeada")
    void givenDefaultContext_whenListarMovimientosDeInventario_thenRetornaListaMapeada() {
        List<Inventario> movimientos = List.of(new Inventario());
        List<InventarioResponseDTO> dtos = List.of(new InventarioResponseDTO());
        when(inventarioService.findAll()).thenReturn(movimientos);
        when(inventarioMapper.toResponseList(movimientos)).thenReturn(dtos);

        assertThat(inventarioController.listarMovimientosDeInventario()).isSameAs(dtos);
    }

    @Test
    @DisplayName("GIVEN Existe WHEN Obtener Movimiento Por Id THEN Retorna Ok")
    void givenExiste_whenObtenerMovimientoPorId_thenRetornaOk() {
        Inventario inventario = new Inventario();
        InventarioResponseDTO dto = new InventarioResponseDTO();
        when(inventarioService.findById(1L)).thenReturn(inventario);
        when(inventarioMapper.toResponse(inventario)).thenReturn(dto);

        ResponseEntity<InventarioResponseDTO> response = inventarioController.obtenerMovimientoPorId(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dto);
    }

    @Test
    @DisplayName("GIVEN No Existe WHEN Obtener Movimiento Por Id THEN Retorna404")
    void givenNoExiste_whenObtenerMovimientoPorId_thenRetorna404() {
        when(inventarioService.findById(99L)).thenReturn(null);

        ResponseEntity<InventarioResponseDTO> response = inventarioController.obtenerMovimientoPorId(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("GIVEN Default Context WHEN Registrar Movimiento THEN Retorna Dto")
    void givenDefaultContext_whenRegistrarMovimiento_thenRetornaDto() {
        InventarioRequestDTO request = new InventarioRequestDTO();
        Inventario entity = new Inventario();
        Inventario saved = new Inventario();
        InventarioResponseDTO dto = new InventarioResponseDTO();
        when(inventarioMapper.toEntity(request)).thenReturn(entity);
        when(inventarioService.save(entity)).thenReturn(saved);
        when(inventarioMapper.toResponse(saved)).thenReturn(dto);

        assertThat(inventarioController.registrarMovimiento(request)).isSameAs(dto);
    }

    @Test
    @DisplayName("GIVEN Existe WHEN Actualizar Movimiento THEN Retorna Ok")
    void givenExiste_whenActualizarMovimiento_thenRetornaOk() {
        InventarioRequestDTO request = new InventarioRequestDTO();
        Inventario saved = new Inventario();
        InventarioResponseDTO dto = new InventarioResponseDTO();
        when(inventarioService.findById(1L)).thenReturn(new Inventario());
        when(inventarioMapper.toEntity(request)).thenReturn(new Inventario());
        when(inventarioService.save(any(Inventario.class))).thenReturn(saved);
        when(inventarioMapper.toResponse(saved)).thenReturn(dto);

        ResponseEntity<InventarioResponseDTO> response = inventarioController.actualizarMovimiento(1L, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dto);
        assertThat(request.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("GIVEN No Existe WHEN Actualizar Movimiento THEN Retorna404")
    void givenNoExiste_whenActualizarMovimiento_thenRetorna404() {
        when(inventarioService.findById(99L)).thenReturn(null);

        ResponseEntity<InventarioResponseDTO> response =
                inventarioController.actualizarMovimiento(99L, new InventarioRequestDTO());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("GIVEN Existe WHEN Eliminar Movimiento THEN Retorna204")
    void givenExiste_whenEliminarMovimiento_thenRetorna204() {
        when(inventarioService.findById(1L)).thenReturn(new Inventario());

        ResponseEntity<Void> response = inventarioController.eliminarMovimiento(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(inventarioService).deleteById(1L);
    }

    @Test
    @DisplayName("GIVEN No Existe WHEN Eliminar Movimiento THEN Retorna404")
    void givenNoExiste_whenEliminarMovimiento_thenRetorna404() {
        when(inventarioService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> response = inventarioController.eliminarMovimiento(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
