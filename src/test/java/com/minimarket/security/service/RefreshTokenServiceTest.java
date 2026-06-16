package com.minimarket.security.service;

import com.minimarket.entity.RefreshToken;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.RefreshTokenRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.exception.InvalidRefreshTokenException;
import com.minimarket.security.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    @Test
    void createRefreshToken_usuarioValido_guardaToken() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuario));
        when(jwtUtil.getRefreshExpiration()).thenReturn(604_800_000L);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        RefreshToken created = refreshTokenService.createRefreshToken("cliente1", "refresh-value");

        assertThat(created.getToken()).isEqualTo("refresh-value");
        assertThat(created.getUsuario()).isSameAs(usuario);
        assertThat(created.isRevoked()).isFalse();
        assertThat(created.getExpiryDate()).isAfter(LocalDateTime.now());
    }

    @Test
    void createRefreshToken_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findByUsername("desconocido")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> refreshTokenService.createRefreshToken("desconocido", "token"))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessageContaining("Usuario no encontrado");
    }

    @Test
    void verifyRefreshToken_noRegistrado_lanzaExcepcion() {
        when(refreshTokenRepository.findByToken("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> refreshTokenService.verifyRefreshToken("missing"))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessageContaining("no registrado");
    }

    @Test
    void verifyRefreshToken_revocado_lanzaExcepcion() {
        RefreshToken token = buildToken("abc", false);
        token.setRevoked(true);
        when(refreshTokenRepository.findByToken("abc")).thenReturn(Optional.of(token));

        assertThatThrownBy(() -> refreshTokenService.verifyRefreshToken("abc"))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessageContaining("revocado");
    }

    @Test
    void verifyRefreshToken_expirado_lanzaExcepcion() {
        RefreshToken token = buildToken("abc", false);
        token.setExpiryDate(LocalDateTime.now().minusMinutes(1));
        when(refreshTokenRepository.findByToken("abc")).thenReturn(Optional.of(token));

        assertThatThrownBy(() -> refreshTokenService.verifyRefreshToken("abc"))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessageContaining("expirado");
    }

    @Test
    void verifyRefreshToken_noEsRefresh_lanzaExcepcion() {
        RefreshToken token = buildToken("abc", false);
        when(refreshTokenRepository.findByToken("abc")).thenReturn(Optional.of(token));
        when(jwtUtil.isRefreshToken("abc")).thenReturn(false);

        assertThatThrownBy(() -> refreshTokenService.verifyRefreshToken("abc"))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessageContaining("no es de tipo refresh");
    }

    @Test
    void verifyRefreshToken_jwtInvalido_lanzaExcepcion() {
        RefreshToken token = buildToken("abc", false);
        when(refreshTokenRepository.findByToken("abc")).thenReturn(Optional.of(token));
        when(jwtUtil.isRefreshToken("abc")).thenReturn(true);
        when(jwtUtil.validateToken("abc", "cliente1")).thenReturn(false);

        assertThatThrownBy(() -> refreshTokenService.verifyRefreshToken("abc"))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessageContaining("inválido");
    }

    @Test
    void verifyRefreshToken_valido_retornaToken() {
        RefreshToken token = buildToken("abc", false);
        when(refreshTokenRepository.findByToken("abc")).thenReturn(Optional.of(token));
        when(jwtUtil.isRefreshToken("abc")).thenReturn(true);
        when(jwtUtil.validateToken("abc", "cliente1")).thenReturn(true);

        RefreshToken verified = refreshTokenService.verifyRefreshToken("abc");

        assertThat(verified).isSameAs(token);
    }

    @Test
    void revokeToken_existente_marcaRevocado() {
        RefreshToken token = buildToken("abc", false);
        when(refreshTokenRepository.findByToken("abc")).thenReturn(Optional.of(token));
        when(refreshTokenRepository.save(token)).thenReturn(token);

        refreshTokenService.revokeToken("abc");

        assertThat(token.isRevoked()).isTrue();
        verify(refreshTokenRepository).save(token);
    }

    @Test
    void revokeToken_inexistente_noHaceNada() {
        when(refreshTokenRepository.findByToken("missing")).thenReturn(Optional.empty());

        refreshTokenService.revokeToken("missing");

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void revokeAndReplace_revocaYCreaNuevoToken() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        RefreshToken oldToken = buildToken("old", false);
        when(refreshTokenRepository.findByToken("old")).thenReturn(Optional.of(oldToken));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuario));
        when(jwtUtil.getRefreshExpiration()).thenReturn(604_800_000L);

        refreshTokenService.revokeAndReplace("old", "new", "cliente1");

        assertThat(oldToken.isRevoked()).isTrue();
        verify(refreshTokenRepository, times(2)).save(any(RefreshToken.class));
    }

    private RefreshToken buildToken(String value, boolean revoked) {
        RefreshToken token = new RefreshToken();
        token.setToken(value);
        token.setRevoked(revoked);
        token.setExpiryDate(LocalDateTime.now().plusDays(1));
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        token.setUsuario(usuario);
        return token;
    }
}
