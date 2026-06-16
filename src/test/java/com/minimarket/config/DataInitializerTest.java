package com.minimarket.config;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.constants.SecurityRoles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Method;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DataInitializerTest {

    @Mock
    private RolRepository rolRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DataInitializer dataInitializer;

    private Rol rolCliente;
    private Rol rolEmpleado;
    private Rol rolGerente;

    @BeforeEach
    void setUp() {
        rolCliente = rol(SecurityRoles.CLIENTE);
        rolEmpleado = rol(SecurityRoles.EMPLEADO);
        rolGerente = rol(SecurityRoles.GERENTE);
    }

    @Test
    void run_conBaseVacia_creaRolesUsuariosYSemillaCatalogo() {
        stubGuardadoRepositorios();
        stubRolesNuevos();
        when(usuarioRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(categoriaRepository.count()).thenReturn(0L);

        dataInitializer.run();

        verify(rolRepository, times(3)).save(any(Rol.class));
        verify(categoriaRepository, times(5)).save(any(Categoria.class));
        verify(productoRepository, times(7)).save(any(Producto.class));
        verify(inventarioRepository, times(7)).save(any(Inventario.class));
    }

    @Test
    void run_siYaHayCategorias_noSemillaCatalogo() {
        stubGuardadoRepositorios();
        stubRolesNuevos();
        when(usuarioRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(categoriaRepository.count()).thenReturn(3L);

        dataInitializer.run();

        verify(categoriaRepository, never()).save(any(Categoria.class));
        verify(productoRepository, never()).save(any(Producto.class));
        verify(inventarioRepository, never()).save(any(Inventario.class));
    }

    @Test
    void run_siRolesYaExisten_noLosRecrea() {
        when(rolRepository.findByNombre(SecurityRoles.CLIENTE)).thenReturn(Optional.of(rolCliente));
        when(rolRepository.findByNombre(SecurityRoles.EMPLEADO)).thenReturn(Optional.of(rolEmpleado));
        when(rolRepository.findByNombre(SecurityRoles.GERENTE)).thenReturn(Optional.of(rolGerente));
        when(usuarioRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(categoriaRepository.count()).thenReturn(1L);

        dataInitializer.run();

        verify(rolRepository, never()).save(any(Rol.class));
    }

    @Test
    void run_usuarioExistenteConPerfilCompleto_noSobrescribeDatos() {
        stubRolesNuevos();
        when(rolRepository.save(any(Rol.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario clienteExistente = usuarioConPerfilCompleto("cliente1");
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(clienteExistente));
        when(usuarioRepository.findByUsername("empleado1")).thenReturn(Optional.empty());
        when(usuarioRepository.findByUsername("gerente1")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(categoriaRepository.count()).thenReturn(1L);

        dataInitializer.run();

        assertThat(clienteExistente.getNombre()).isEqualTo("Juan");
        assertThat(clienteExistente.getApellido()).isEqualTo("Perez");
        assertThat(clienteExistente.getEmail()).isEqualTo("juan@test.cl");
        assertThat(clienteExistente.getDireccion()).isEqualTo("Calle 1");
        verify(usuarioRepository).save(clienteExistente);
    }

    @Test
    void run_usuarioExistenteConCamposBlank_completaPerfil() {
        stubRolesNuevos();
        when(rolRepository.save(any(Rol.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario clienteExistente = new Usuario();
        clienteExistente.setUsername("cliente1");
        clienteExistente.setNombre("   ");
        clienteExistente.setApellido("");
        clienteExistente.setEmail(" ");
        clienteExistente.setDireccion("  ");

        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(clienteExistente));
        when(usuarioRepository.findByUsername("empleado1")).thenReturn(Optional.empty());
        when(usuarioRepository.findByUsername("gerente1")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(categoriaRepository.count()).thenReturn(1L);

        dataInitializer.run();

        assertThat(clienteExistente.getNombre()).isEqualTo("Cliente");
        assertThat(clienteExistente.getApellido()).isEqualTo("Demo");
        assertThat(clienteExistente.getEmail()).isEqualTo("cliente1@minimarket.cl");
        assertThat(clienteExistente.getDireccion()).isEqualTo("Av. Principal 100, Santiago");
    }

    @Test
    void run_lanzaExcepcionSiRolNoExisteAlCrearUsuario() {
        when(rolRepository.findByNombre(SecurityRoles.CLIENTE))
                .thenReturn(Optional.empty(), Optional.empty());
        when(rolRepository.findByNombre(SecurityRoles.EMPLEADO)).thenReturn(Optional.empty());
        when(rolRepository.findByNombre(SecurityRoles.GERENTE)).thenReturn(Optional.empty());
        when(rolRepository.save(any(Rol.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> dataInitializer.run())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Rol no encontrado: " + SecurityRoles.CLIENTE);
    }

    @Test
    void capitalizar_valorNull_retornaUsuario() throws Exception {
        assertThat(invocarCapitalizar(null)).isEqualTo("Usuario");
    }

    @Test
    void capitalizar_valorVacio_retornaUsuario() throws Exception {
        assertThat(invocarCapitalizar("")).isEqualTo("Usuario");
    }

    @Test
    void capitalizar_valorValido_capitalizaPrimeraLetra() throws Exception {
        assertThat(invocarCapitalizar("cliente")).isEqualTo("Cliente");
    }

    private void stubGuardadoRepositorios() {
        when(rolRepository.save(any(Rol.class))).thenAnswer(inv -> inv.getArgument(0));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(inventarioRepository.save(any(Inventario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
    }

    private void stubRolesNuevos() {
        when(rolRepository.findByNombre(SecurityRoles.CLIENTE))
                .thenReturn(Optional.empty(), Optional.of(rolCliente));
        when(rolRepository.findByNombre(SecurityRoles.EMPLEADO))
                .thenReturn(Optional.empty(), Optional.of(rolEmpleado));
        when(rolRepository.findByNombre(SecurityRoles.GERENTE))
                .thenReturn(Optional.empty(), Optional.of(rolGerente));
    }

    private static Rol rol(String nombre) {
        Rol rol = new Rol();
        rol.setNombre(nombre);
        return rol;
    }

    private static Usuario usuarioConPerfilCompleto(String username) {
        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setNombre("Juan");
        usuario.setApellido("Perez");
        usuario.setEmail("juan@test.cl");
        usuario.setDireccion("Calle 1");
        return usuario;
    }

    private String invocarCapitalizar(String value) throws Exception {
        Method method = DataInitializer.class.getDeclaredMethod("capitalizar", String.class);
        method.setAccessible(true);
        return (String) method.invoke(dataInitializer, value);
    }
}
