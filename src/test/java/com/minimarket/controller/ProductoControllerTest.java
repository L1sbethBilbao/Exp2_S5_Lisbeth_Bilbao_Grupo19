package com.minimarket.controller;

import com.minimarket.dto.producto.ProductoRequestDTO;
import com.minimarket.dto.producto.ProductoResponseDTO;
import com.minimarket.entity.Producto;
import com.minimarket.mapper.ProductoMapper;
import com.minimarket.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private ProductoService productoService;

    @Mock
    private ProductoMapper productoMapper;

    @InjectMocks
    private ProductoController productoController;

    @Test
    void listarProductos_retornaListaMapeada() {
        List<Producto> productos = List.of(new Producto());
        List<ProductoResponseDTO> dtos = List.of(new ProductoResponseDTO());
        when(productoService.findAll()).thenReturn(productos);
        when(productoMapper.toResponseList(productos)).thenReturn(dtos);

        assertThat(productoController.listarProductos()).isSameAs(dtos);
    }

    @Test
    void obtenerProductoPorId_existe_retornaOk() {
        Producto producto = new Producto();
        ProductoResponseDTO dto = new ProductoResponseDTO();
        when(productoService.findById(1L)).thenReturn(producto);
        when(productoMapper.toResponse(producto)).thenReturn(dto);

        ResponseEntity<ProductoResponseDTO> response = productoController.obtenerProductoPorId(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dto);
    }

    @Test
    void obtenerProductoPorId_noExiste_retorna404() {
        when(productoService.findById(99L)).thenReturn(null);

        ResponseEntity<ProductoResponseDTO> response = productoController.obtenerProductoPorId(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void guardarProducto_retornaDto() {
        ProductoRequestDTO request = new ProductoRequestDTO();
        Producto entity = new Producto();
        Producto saved = new Producto();
        ProductoResponseDTO dto = new ProductoResponseDTO();
        when(productoMapper.toEntity(request)).thenReturn(entity);
        when(productoService.save(entity)).thenReturn(saved);
        when(productoMapper.toResponse(saved)).thenReturn(dto);

        assertThat(productoController.guardarProducto(request)).isSameAs(dto);
    }

    @Test
    void actualizarProducto_existe_retornaOk() {
        ProductoRequestDTO request = new ProductoRequestDTO();
        Producto existente = new Producto();
        Producto saved = new Producto();
        ProductoResponseDTO dto = new ProductoResponseDTO();
        when(productoService.findById(1L)).thenReturn(existente);
        when(productoMapper.toEntity(request)).thenReturn(new Producto());
        when(productoService.save(org.mockito.ArgumentMatchers.any(Producto.class))).thenReturn(saved);
        when(productoMapper.toResponse(saved)).thenReturn(dto);

        ResponseEntity<ProductoResponseDTO> response = productoController.actualizarProducto(1L, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dto);
        assertThat(request.getId()).isEqualTo(1L);
    }

    @Test
    void actualizarProducto_noExiste_retorna404() {
        when(productoService.findById(99L)).thenReturn(null);

        ResponseEntity<ProductoResponseDTO> response =
                productoController.actualizarProducto(99L, new ProductoRequestDTO());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void eliminarProducto_existe_retorna204() {
        when(productoService.findById(1L)).thenReturn(new Producto());

        ResponseEntity<Void> response = productoController.eliminarProducto(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(productoService).deleteById(1L);
    }

    @Test
    void eliminarProducto_noExiste_retorna404() {
        when(productoService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> response = productoController.eliminarProducto(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
