package com.minimarket.security.service;

import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.config.LoginAttemptProperties;
import com.minimarket.security.exception.AccountLockedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginAttemptServiceTest {

    @Mock
    private LoginAttemptProperties properties;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private LoginAttemptService loginAttemptService;

    @Test
    void checkNotBlocked_usuarioInexistente_noHaceNada() {
        when(usuarioRepository.findByUsername("desconocido")).thenReturn(Optional.empty());

        loginAttemptService.checkNotBlocked("desconocido");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void checkNotBlocked_cuentaDesbloqueada_noLanzaExcepcion() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setAccountLocked(false);
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuario));

        loginAttemptService.checkNotBlocked("cliente1");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void checkNotBlocked_cuentaBloqueada_lanzaExcepcion() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setAccountLocked(true);
        usuario.setLockedUntil(LocalDateTime.now().plusMinutes(30));
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuario));

        assertThatThrownBy(() -> loginAttemptService.checkNotBlocked("cliente1"))
                .isInstanceOf(AccountLockedException.class);
    }

    @Test
    void checkNotBlocked_cuentaBloqueadaSinFecha_lanzaExcepcion() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setAccountLocked(true);
        usuario.setLockedUntil(null);
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuario));

        assertThatThrownBy(() -> loginAttemptService.checkNotBlocked("cliente1"))
                .isInstanceOf(AccountLockedException.class);

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void checkNotBlocked_bloqueoExpirado_desbloqueaCuenta() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setAccountLocked(true);
        usuario.setLockedUntil(LocalDateTime.now().minusMinutes(1));
        usuario.setFailedLoginAttempts(5);
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuario));

        loginAttemptService.checkNotBlocked("cliente1");

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().isAccountLocked()).isFalse();
        assertThat(captor.getValue().getFailedLoginAttempts()).isZero();
        assertThat(captor.getValue().getLockedUntil()).isNull();
    }

    @Test
    void loginFailed_usuarioInexistente_noGuarda() {
        when(usuarioRepository.findByUsername("desconocido")).thenReturn(Optional.empty());

        loginAttemptService.loginFailed("desconocido");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void loginFailed_bajoMaxIntentos_incrementaContador() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setFailedLoginAttempts(1);
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuario));
        when(properties.getMaxAttempts()).thenReturn(5);

        loginAttemptService.loginFailed("cliente1");

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().getFailedLoginAttempts()).isEqualTo(2);
        assertThat(captor.getValue().isAccountLocked()).isFalse();
    }

    @Test
    void loginFailed_alcanzaMaxIntentos_bloqueaCuenta() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setFailedLoginAttempts(4);
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuario));
        when(properties.getMaxAttempts()).thenReturn(5);
        when(properties.getLockMinutes()).thenReturn(15);

        loginAttemptService.loginFailed("cliente1");

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().getFailedLoginAttempts()).isEqualTo(5);
        assertThat(captor.getValue().isAccountLocked()).isTrue();
        assertThat(captor.getValue().getLockedUntil()).isNotNull();
    }

    @Test
    void loginSucceeded_reiniciaContadores() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setFailedLoginAttempts(3);
        usuario.setAccountLocked(true);
        usuario.setLockedUntil(LocalDateTime.now().plusMinutes(10));
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuario));

        loginAttemptService.loginSucceeded("cliente1");

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().getFailedLoginAttempts()).isZero();
        assertThat(captor.getValue().isAccountLocked()).isFalse();
        assertThat(captor.getValue().getLockedUntil()).isNull();
    }

    @Test
    void loginSucceeded_usuarioInexistente_noGuarda() {
        when(usuarioRepository.findByUsername("desconocido")).thenReturn(Optional.empty());

        loginAttemptService.loginSucceeded("desconocido");

        verify(usuarioRepository, never()).save(any());
    }
}
