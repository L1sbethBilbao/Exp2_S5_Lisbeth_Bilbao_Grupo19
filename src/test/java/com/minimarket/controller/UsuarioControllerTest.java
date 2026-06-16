package com.minimarket.controller;

import com.minimarket.dto.usuario.UsuarioRequestDTO;
import com.minimarket.dto.usuario.UsuarioResponseDTO;
import com.minimarket.entity.Usuario;
import com.minimarket.mapper.UsuarioMapper;
import com.minimarket.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private UsuarioMapper usuarioMapper;

    @InjectMocks
    private UsuarioController usuarioController;

    @Test
    void listarUsuarios_retornaListaMapeada() {
        List<Usuario> usuarios = List.of(new Usuario());
        List<UsuarioResponseDTO> dtos = List.of(new UsuarioResponseDTO());
        when(usuarioService.findAll()).thenReturn(usuarios);
        when(usuarioMapper.toResponseList(usuarios)).thenReturn(dtos);

        assertThat(usuarioController.listarUsuarios()).isSameAs(dtos);
    }

    @Test
    void obtenerUsuarioPorId_existe_retornaOk() {
        Usuario usuario = new Usuario();
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioMapper.toResponse(usuario)).thenReturn(dto);

        ResponseEntity<UsuarioResponseDTO> response = usuarioController.obtenerUsuarioPorId(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dto);
    }

    @Test
    void obtenerUsuarioPorId_noExiste_retorna404() {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<UsuarioResponseDTO> response = usuarioController.obtenerUsuarioPorId(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    @Test
    void guardarUsuario_retornaDto() {
        UsuarioRequestDTO request = new UsuarioRequestDTO();
        Usuario saved = new Usuario();
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        when(usuarioService.saveFromDto(request)).thenReturn(saved);
        when(usuarioMapper.toResponse(saved)).thenReturn(dto);

        assertThat(usuarioController.guardarUsuario(request)).isSameAs(dto);
    }

    @Test
    void actualizarUsuario_existe_retornaOk() {
        UsuarioRequestDTO request = new UsuarioRequestDTO();
        Usuario usuario = new Usuario();
        Usuario saved = new Usuario();
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioService.saveFromDto(request)).thenReturn(saved);
        when(usuarioMapper.toResponse(saved)).thenReturn(dto);

        ResponseEntity<UsuarioResponseDTO> response = usuarioController.actualizarUsuario(1L, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dto);
        assertThat(request.getId()).isEqualTo(1L);
    }

    @Test
    void actualizarUsuario_noExiste_retorna404() {
        UsuarioRequestDTO request = new UsuarioRequestDTO();
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<UsuarioResponseDTO> response = usuarioController.actualizarUsuario(99L, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void eliminarUsuario_existe_retorna204() {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(new Usuario()));

        ResponseEntity<Void> response = usuarioController.eliminarUsuario(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(usuarioService).deleteById(1L);
    }

    @Test
    void eliminarUsuario_noExiste_retorna404() {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<Void> response = usuarioController.eliminarUsuario(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
