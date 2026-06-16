package com.minimarket.service.impl;

import com.minimarket.entity.Inventario;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.util.InputSanitizer;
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
class InventarioServiceImplTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private InputSanitizer inputSanitizer;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    @Test
    void findAll_retornaLista() {
        Inventario inventario = new Inventario();
        when(inventarioRepository.findAll()).thenReturn(List.of(inventario));

        assertThat(inventarioService.findAll()).containsExactly(inventario);
    }

    @Test
    void findById_existe_retornaInventario() {
        Inventario inventario = new Inventario();
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));

        assertThat(inventarioService.findById(1L)).isSameAs(inventario);
    }

    @Test
    void findById_noExiste_retornaNull() {
        when(inventarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(inventarioService.findById(99L)).isNull();
    }

    @Test
    void save_guardaInventario() {
        Inventario inventario = new Inventario();
        when(inventarioRepository.save(inventario)).thenReturn(inventario);

        assertThat(inventarioService.save(inventario)).isSameAs(inventario);
    }

    @Test
    void deleteById_invocaRepositorio() {
        inventarioService.deleteById(4L);

        verify(inventarioRepository).deleteById(4L);
    }

    @Test
    void findByProductoId_retornaMovimientos() {
        Inventario inventario = new Inventario();
        when(inventarioRepository.findByProductoId(8L)).thenReturn(List.of(inventario));

        assertThat(inventarioService.findByProductoId(8L)).containsExactly(inventario);
    }

    @Test
    void save_sanitizaTipoMovimiento() {
        Inventario inventario = new Inventario();
        inventario.setTipoMovimiento("  entrada  ");

        when(inputSanitizer.sanitize(org.mockito.ArgumentMatchers.anyString()))
                .thenAnswer(inv -> inv.getArgument(0, String.class).trim());
        when(inventarioRepository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(inv -> inv.getArgument(0));

        Inventario saved = inventarioService.save(inventario);

        assertThat(saved.getTipoMovimiento()).isEqualTo("entrada");
        verify(inputSanitizer, org.mockito.Mockito.atLeastOnce()).sanitize("  entrada  ");
    }
}
