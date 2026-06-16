package com.minimarket.service.impl;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.repository.DetalleVentaRepository;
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
class DetalleVentaServiceImplTest {

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    @InjectMocks
    private DetalleVentaServiceImpl detalleVentaService;

    @Test
    void findAll_retornaLista() {
        DetalleVenta detalle = new DetalleVenta();
        when(detalleVentaRepository.findAll()).thenReturn(List.of(detalle));

        assertThat(detalleVentaService.findAll()).containsExactly(detalle);
    }

    @Test
    void findById_existe_retornaDetalle() {
        DetalleVenta detalle = new DetalleVenta();
        when(detalleVentaRepository.findById(1L)).thenReturn(Optional.of(detalle));

        assertThat(detalleVentaService.findById(1L)).isSameAs(detalle);
    }

    @Test
    void findById_noExiste_retornaNull() {
        when(detalleVentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(detalleVentaService.findById(99L)).isNull();
    }

    @Test
    void save_guardaDetalle() {
        DetalleVenta detalle = new DetalleVenta();
        when(detalleVentaRepository.save(detalle)).thenReturn(detalle);

        assertThat(detalleVentaService.save(detalle)).isSameAs(detalle);
    }

    @Test
    void deleteById_invocaRepositorio() {
        detalleVentaService.deleteById(2L);

        verify(detalleVentaRepository).deleteById(2L);
    }

    @Test
    void findByVentaId_retornaDetalles() {
        DetalleVenta detalle = new DetalleVenta();
        when(detalleVentaRepository.findByVentaId(7L)).thenReturn(List.of(detalle));

        assertThat(detalleVentaService.findByVentaId(7L)).containsExactly(detalle);
    }
}
