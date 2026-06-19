package com.minimarket.mapper;

import com.minimarket.dto.usuario.UsuarioRequestDTO;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.security.constants.SecurityRoles;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = MapperTestConfiguration.class)
class UsuarioMapperTest {

    @Autowired
    private UsuarioMapper mapper;

    @Test
    void toResponse_mapeaUsuarioConRoles() {
        Rol rol = new Rol();
        rol.setId(1L);
        rol.setNombre(SecurityRoles.CLIENTE);

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");
        usuario.setNombre("Cliente");
        usuario.setApellido("Demo");
        usuario.setEmail("cliente1@minimarket.cl");
        usuario.setDireccion("Av. Principal");
        usuario.setMfaEnabled(true);
        usuario.setRoles(Set.of(rol));

        var dto = mapper.toResponse(usuario);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getUsername()).isEqualTo("cliente1");
        assertThat(dto.getRoles()).hasSize(1);
        assertThat(dto.getRoles().get(0).getNombre()).isEqualTo(SecurityRoles.CLIENTE);
        assertThat(dto.isMfaEnabled()).isTrue();
    }

    @Test
    void toResponse_sinRoles_retornaListaVacia() {
        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setUsername("sin-roles");

        assertThat(mapper.toResponse(usuario).getRoles()).isEmpty();
    }

    @Test
    void toResponse_null_retornaNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void toResponseList_mapeaLista() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");

        assertThat(mapper.toResponseList(List.of(usuario))).hasSize(1);
    }

    @Test
    void toResponseList_null_retornaNull() {
        assertThat(mapper.toResponseList(null)).isNull();
    }

    @Test
    void toEntity_mapeaDto() {
        UsuarioRequestDTO dto = new UsuarioRequestDTO();
        dto.setId(3L);
        dto.setUsername("nuevo");
        dto.setPassword("hash");
        dto.setNombre("Nuevo");
        dto.setApellido("Usuario");
        dto.setEmail("nuevo@minimarket.cl");
        dto.setDireccion("Calle 1");

        Usuario entity = mapper.toEntity(dto);

        assertThat(entity.getId()).isEqualTo(3L);
        assertThat(entity.getUsername()).isEqualTo("nuevo");
        assertThat(entity.getPassword()).isEqualTo("hash");
        assertThat(entity.getNombre()).isEqualTo("Nuevo");
    }

    @Test
    void toEntity_null_retornaNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void rolesToDto_null_retornaListaVacia() {
        assertThat(mapper.rolesToDto(null)).isEmpty();
    }
}
