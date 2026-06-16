package com.minimarket.service.impl;

import com.minimarket.entity.Categoria;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.util.InputSanitizer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceImplTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private InputSanitizer inputSanitizer;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    @Test
    void findAll_retornaListaSanitizada() {
        Categoria categoria = new Categoria();
        categoria.setNombre("Bebidas");
        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(categoriaService.findAll()).hasSize(1);
        verify(inputSanitizer).sanitize("Bebidas");
    }

    @Test
    void findById_existe_retornaCategoriaSanitizada() {
        Categoria categoria = new Categoria();
        categoria.setNombre("Lácteos");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(categoriaService.findById(1L)).isSameAs(categoria);
    }

    @Test
    void findById_noExiste_retornaNull() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(categoriaService.findById(99L)).isNull();
    }

    @Test
    void save_sanitizaEntradaYSalida() {
        Categoria categoria = new Categoria();
        categoria.setNombre("Snacks");
        when(categoriaRepository.save(categoria)).thenReturn(categoria);
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        Categoria saved = categoriaService.save(categoria);

        assertThat(saved).isSameAs(categoria);
        verify(categoriaRepository).save(categoria);
    }

    @Test
    void deleteById_invocaRepositorio() {
        categoriaService.deleteById(2L);

        verify(categoriaRepository).deleteById(2L);
    }
}
