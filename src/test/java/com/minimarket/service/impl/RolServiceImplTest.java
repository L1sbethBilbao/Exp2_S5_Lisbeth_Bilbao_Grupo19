package com.minimarket.service.impl;

import com.minimarket.entity.Rol;
import com.minimarket.repository.RolRepository;
import com.minimarket.security.constants.SecurityRoles;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RolServiceImplTest {

    @Mock
    private RolRepository rolRepository;

    @InjectMocks
    private RolServiceImpl rolService;

    @Test
    void findByNombre_existe_retornaRol() {
        Rol rol = new Rol();
        rol.setNombre(SecurityRoles.CLIENTE);
        when(rolRepository.findByNombre(SecurityRoles.CLIENTE)).thenReturn(Optional.of(rol));

        assertThat(rolService.findByNombre(SecurityRoles.CLIENTE)).contains(rol);
    }

    @Test
    void findByNombre_noExiste_retornaVacio() {
        when(rolRepository.findByNombre("INEXISTENTE")).thenReturn(Optional.empty());

        assertThat(rolService.findByNombre("INEXISTENTE")).isEmpty();
    }
}
