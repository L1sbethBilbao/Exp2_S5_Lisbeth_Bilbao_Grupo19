package com.minimarket.service.impl;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.exception.UsuarioIncompletoException;
import com.minimarket.mapper.UsuarioMapper;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.constants.SecurityRoles;
import com.minimarket.service.impl.UsuarioServiceImpl;
import com.minimarket.util.InputSanitizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private UsuarioMapper usuarioMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private InputSanitizer inputSanitizer;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuarioCompleto;

    @BeforeEach
    void setUp() {
        Rol cliente = new Rol();
        cliente.setId(1L);
        cliente.setNombre(SecurityRoles.CLIENTE);

        usuarioCompleto = new Usuario();
        usuarioCompleto.setId(1L);
        usuarioCompleto.setUsername("cliente1");
        usuarioCompleto.setNombre("Lisbeth");
        usuarioCompleto.setApellido("Bilbao");
        usuarioCompleto.setEmail("cliente1@minimarket.cl");
        usuarioCompleto.setDireccion("Av. Principal 100");
        usuarioCompleto.setRoles(new HashSet<>(Set.of(cliente)));
    }

    @Test
    void usuarioConTodosLosCampos_esValido() {
        assertThat(usuarioService.tieneDatosCompletos(usuarioCompleto)).isTrue();
        assertThat(usuarioService.puedeRegistrarVenta(usuarioCompleto)).isTrue();
    }

    @Test
    void validarDatosCompletos_usuarioCompleto_noLanzaExcepcion() {
        usuarioService.validarDatosCompletos(usuarioCompleto);
    }

    @Test
    void validarPuedeRegistrarVenta_usuarioConRolValido_noLanzaExcepcion() {
        usuarioService.validarPuedeRegistrarVenta(usuarioCompleto);
    }

    @Test
    void usuarioSinEmail_lanzaExcepcion() {
        usuarioCompleto.setEmail(null);
        assertThatThrownBy(() -> usuarioService.validarDatosCompletos(usuarioCompleto))
                .isInstanceOf(UsuarioIncompletoException.class)
                .hasMessageContaining("email");
    }

    @Test
    void usuarioSinApellido_lanzaExcepcion() {
        usuarioCompleto.setApellido(" ");
        assertThatThrownBy(() -> usuarioService.validarDatosCompletos(usuarioCompleto))
                .isInstanceOf(UsuarioIncompletoException.class);
    }

    @Test
    void usuarioSinDireccion_lanzaExcepcion() {
        usuarioCompleto.setDireccion(null);
        assertThatThrownBy(() -> usuarioService.validarDatosCompletos(usuarioCompleto))
                .isInstanceOf(UsuarioIncompletoException.class)
                .hasMessageContaining("dirección");
    }

    @Test
    void usuarioSinRolValido_noPuedeRegistrarVenta() {
        usuarioCompleto.setRoles(new HashSet<>());
        assertThat(usuarioService.puedeRegistrarVenta(usuarioCompleto)).isFalse();
        assertThatThrownBy(() -> usuarioService.validarPuedeRegistrarVenta(usuarioCompleto))
                .isInstanceOf(UsuarioIncompletoException.class);
    }

    @Test
    void findAll_retornaListaSanitizada() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuarioCompleto));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.findAll()).hasSize(1);
    }

    @Test
    void findByUsername_retornaUsuario() {
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuarioCompleto));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.findByUsername("cliente1")).isPresent();
    }

    @Test
    void save_nuevoUsuario_codificaPassword() {
        Usuario nuevo = new Usuario();
        nuevo.setUsername("nuevo2");
        nuevo.setPassword("plain");
        nuevo.setNombre("N");
        nuevo.setApellido("A");
        nuevo.setEmail("n@t.cl");
        nuevo.setDireccion("D");

        when(passwordEncoder.encode("plain")).thenReturn("$2a$hash");
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario saved = usuarioService.save(nuevo);

        assertThat(saved.getPassword()).startsWith("$2a$");
    }

    @Test
    void save_usuarioExistente_preservaPasswordSiVieneVacio() {
        Usuario existing = new Usuario();
        existing.setId(1L);
        existing.setPassword("$2a$existing");
        existing.setTotpSecret("secret");
        existing.setMfaEnabled(true);

        Usuario update = new Usuario();
        update.setId(1L);
        update.setUsername("cliente1");
        update.setPassword("");
        update.setNombre("Lisbeth");
        update.setApellido("Bilbao");
        update.setEmail("cliente1@minimarket.cl");
        update.setDireccion("Av. Principal 100");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario saved = usuarioService.save(update);

        assertThat(saved.getPassword()).isEqualTo("$2a$existing");
        assertThat(saved.getTotpSecret()).isEqualTo("secret");
    }

    @Test
    void deleteById_invocaRepositorio() {
        usuarioService.deleteById(5L);
        verify(usuarioRepository).deleteById(5L);
    }

    @Test
    void saveFromDto_asignaRolesDesdeRepositorio() {
        com.minimarket.dto.usuario.UsuarioRequestDTO dto = new com.minimarket.dto.usuario.UsuarioRequestDTO();
        dto.setUsername("nuevo");
        dto.setPassword("pass1234");
        dto.setNombre("Ana");
        dto.setApellido("Perez");
        dto.setEmail("ana@test.cl");
        dto.setDireccion("Calle 1");
        dto.setRoleNames(java.util.List.of(SecurityRoles.CLIENTE));

        Rol cliente = new Rol();
        cliente.setNombre(SecurityRoles.CLIENTE);
        Usuario entity = new Usuario();
        entity.setUsername("nuevo");

        when(usuarioMapper.toEntity(dto)).thenReturn(entity);
        when(rolRepository.findByNombre(SecurityRoles.CLIENTE)).thenReturn(java.util.Optional.of(cliente));
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario saved = usuarioService.saveFromDto(dto);

        assertThat(saved.getRoles()).hasSize(1);
        verify(rolRepository).findByNombre(SecurityRoles.CLIENTE);
    }

    @Test
    void findById_usuarioTieneRolAsociado() {
        Rol gerente = new Rol();
        gerente.setId(3L);
        gerente.setNombre(SecurityRoles.GERENTE);

        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("gerente1");
        u.setNombre("Gerente");
        u.setApellido("Demo");
        u.setEmail("gerente1@minimarket.cl");
        u.setDireccion("Av. Principal 100");
        u.setRoles(new HashSet<>(Set.of(gerente)));

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(u));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario found = usuarioService.findById(1L).orElseThrow();
        assertThat(found.getRoles()).extracting(Rol::getNombre).contains(SecurityRoles.GERENTE);
    }

    @Test
    void findById_noExiste_retornaVacio() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(usuarioService.findById(99L)).isEmpty();
    }

    @Test
    void tieneDatosCompletos_usuarioNull_retornaFalse() {
        assertThat(usuarioService.tieneDatosCompletos(null)).isFalse();
    }

    @Test
    void tieneDatosCompletos_sinNombre_retornaFalse() {
        usuarioCompleto.setNombre(null);
        assertThat(usuarioService.tieneDatosCompletos(usuarioCompleto)).isFalse();
    }

    @Test
    void puedeRegistrarVenta_usuarioNull_retornaFalse() {
        assertThat(usuarioService.puedeRegistrarVenta(null)).isFalse();
    }

    @Test
    void puedeRegistrarVenta_rolesNull_retornaFalse() {
        usuarioCompleto.setRoles(null);
        assertThat(usuarioService.puedeRegistrarVenta(usuarioCompleto)).isFalse();
    }

    @Test
    void puedeRegistrarVenta_empleadoYGerente_retornaTrue() {
        Rol empleado = new Rol();
        empleado.setNombre(SecurityRoles.EMPLEADO);
        usuarioCompleto.setRoles(new HashSet<>(Set.of(empleado)));
        assertThat(usuarioService.puedeRegistrarVenta(usuarioCompleto)).isTrue();

        Rol gerente = new Rol();
        gerente.setNombre(SecurityRoles.GERENTE);
        usuarioCompleto.setRoles(new HashSet<>(Set.of(gerente)));
        assertThat(usuarioService.puedeRegistrarVenta(usuarioCompleto)).isTrue();
    }

    @Test
    void save_passwordYaHasheado_noReCodifica() {
        Usuario nuevo = new Usuario();
        nuevo.setUsername("hash1");
        nuevo.setPassword("$2b$alreadyhashed");
        nuevo.setNombre("N");
        nuevo.setApellido("A");
        nuevo.setEmail("h@t.cl");
        nuevo.setDireccion("D");

        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario saved = usuarioService.save(nuevo);

        assertThat(saved.getPassword()).isEqualTo("$2b$alreadyhashed");
        assertThat(saved.getLastLoginAt()).isNotNull();
    }

    @Test
    void saveFromDto_sinRoles_guardaUsuario() {
        com.minimarket.dto.usuario.UsuarioRequestDTO dto = new com.minimarket.dto.usuario.UsuarioRequestDTO();
        dto.setUsername("simple");
        Usuario entity = new Usuario();
        entity.setUsername("simple");

        when(usuarioMapper.toEntity(dto)).thenReturn(entity);
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.saveFromDto(dto).getUsername()).isEqualTo("simple");
    }

    @Test
    void saveFromDto_rolInexistente_lanzaExcepcion() {
        com.minimarket.dto.usuario.UsuarioRequestDTO dto = new com.minimarket.dto.usuario.UsuarioRequestDTO();
        dto.setRoleNames(List.of("INVALIDO"));
        when(usuarioMapper.toEntity(dto)).thenReturn(new Usuario());
        when(rolRepository.findByNombre("INVALIDO")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.saveFromDto(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Rol no encontrado");
    }

    @Test
    void save_usuarioExistente_passwordNull_preservaPassword() {
        Usuario existing = new Usuario();
        existing.setId(1L);
        existing.setPassword("$2a$existing");

        Usuario update = new Usuario();
        update.setId(1L);
        update.setUsername("cliente1");
        update.setPassword(null);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.save(update).getPassword()).isEqualTo("$2a$existing");
    }

    @Test
    void save_nuevoConLastLoginAt_noSobrescribeFecha() {
        LocalDateTime original = LocalDateTime.now().minusDays(2);
        Usuario nuevo = new Usuario();
        nuevo.setUsername("nuevo3");
        nuevo.setLastLoginAt(original);

        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.save(nuevo).getLastLoginAt()).isEqualTo(original);
    }

    @Test
    void save_passwordNull_noIntentaCodificar() {
        Usuario nuevo = new Usuario();
        nuevo.setUsername("nuevo4");
        nuevo.setPassword(null);

        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.save(nuevo).getPassword()).isNull();
    }

    @Test
    void saveFromDto_roleNamesNull_noAsignaRoles() {
        com.minimarket.dto.usuario.UsuarioRequestDTO dto = new com.minimarket.dto.usuario.UsuarioRequestDTO();
        dto.setRoleNames(null);
        Usuario entity = new Usuario();
        when(usuarioMapper.toEntity(dto)).thenReturn(entity);
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.saveFromDto(dto).getRoles()).isNull();
    }

    @Test
    void puedeRegistrarVenta_soloGerente_retornaTrue() {
        Rol gerente = new Rol();
        gerente.setNombre(SecurityRoles.GERENTE);
        usuarioCompleto.setRoles(new HashSet<>(Set.of(gerente)));

        assertThat(usuarioService.puedeRegistrarVenta(usuarioCompleto)).isTrue();
    }

    @Test
    void save_passwordPrefijo2a_noReCodifica() {
        Usuario nuevo = new Usuario();
        nuevo.setUsername("hash2a");
        nuevo.setPassword("$2a$existinghash");

        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.save(nuevo).getPassword()).isEqualTo("$2a$existinghash");
    }

    @Test
    void save_passwordPrefijo2y_noReCodifica() {
        Usuario nuevo = new Usuario();
        nuevo.setUsername("hash2y");
        nuevo.setPassword("$2y$existinghash");

        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.save(nuevo).getPassword()).isEqualTo("$2y$existinghash");
    }

    @Test
    void save_sinUsername_noSanitizaUsername() {
        Usuario nuevo = new Usuario();
        nuevo.setNombre("SinUser");

        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        usuarioService.save(nuevo);

        verify(inputSanitizer, org.mockito.Mockito.never()).sanitize(org.mockito.ArgumentMatchers.isNull());
    }

    @Test
    void saveFromDto_listaRolesVacia_noAsignaRoles() {
        com.minimarket.dto.usuario.UsuarioRequestDTO dto = new com.minimarket.dto.usuario.UsuarioRequestDTO();
        dto.setRoleNames(List.of());
        Usuario entity = new Usuario();
        when(usuarioMapper.toEntity(dto)).thenReturn(entity);
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.saveFromDto(dto).getRoles()).isNull();
    }

    @Test
    void save_passwordBlank_noCodifica() {
        Usuario nuevo = new Usuario();
        nuevo.setUsername("blank");
        nuevo.setPassword("   ");

        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.save(nuevo).getPassword()).isEqualTo("   ");
    }

    @Test
    void puedeRegistrarVenta_rolNoPermitido_retornaFalse() {
        Rol admin = new Rol();
        admin.setNombre("ADMIN");
        usuarioCompleto.setRoles(new HashSet<>(Set.of(admin)));

        assertThat(usuarioService.puedeRegistrarVenta(usuarioCompleto)).isFalse();
    }

    @Test
    void save_usuarioExistente_nuevoPasswordPlain_codifica() {
        Usuario existing = new Usuario();
        existing.setId(1L);
        existing.setPassword("$2a$old");

        Usuario update = new Usuario();
        update.setId(1L);
        update.setUsername("cliente1");
        update.setPassword("nuevaClave");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("nuevaClave")).thenReturn("$2a$new");
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inputSanitizer.sanitize(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(usuarioService.save(update).getPassword()).isEqualTo("$2a$new");
    }
}
