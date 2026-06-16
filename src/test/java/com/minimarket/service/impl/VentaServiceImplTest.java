package com.minimarket.service.impl;

import com.minimarket.dto.venta.VentaItemDTO;
import com.minimarket.dto.venta.VentaRegistroDTO;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.exception.StockInsuficienteException;
import com.minimarket.exception.UsuarioIncompletoException;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.security.constants.SecurityRoles;
import com.minimarket.service.UsuarioService;
import com.minimarket.service.impl.VentaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Usuario usuario;
    private Producto producto;

    @BeforeEach
    void setUp() {
        Rol cliente = new Rol();
        cliente.setNombre(SecurityRoles.CLIENTE);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");
        usuario.setNombre("Lisbeth");
        usuario.setApellido("Bilbao");
        usuario.setEmail("cliente1@minimarket.cl");
        usuario.setDireccion("Av. Principal 100");
        usuario.setRoles(Set.of(cliente));

        producto = new Producto();
        producto.setId(10L);
        producto.setNombre("Arroz");
        producto.setPrecio(1000.0);
        producto.setStock(5);
    }

    @Test
    void calcularTotal_sumaPreciosPorCantidad() {
        DetalleVenta d1 = new DetalleVenta();
        d1.setPrecio(1000.0);
        d1.setCantidad(2);
        DetalleVenta d2 = new DetalleVenta();
        d2.setPrecio(500.0);
        d2.setCantidad(3);

        assertThat(ventaService.calcularTotal(List.of(d1, d2))).isEqualTo(3500.0);
    }

    @Test
    void validarStock_productoConStockSuficiente_noLanzaExcepcion() {
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto));
        ventaService.validarStockDisponible(10L, 3);
    }

    @Test
    void validarStock_productoSinStockSuficiente_lanzaExcepcion() {
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto));
        assertThatThrownBy(() -> ventaService.validarStockDisponible(10L, 10))
                .isInstanceOf(StockInsuficienteException.class);
    }

    @Test
    void registrarVenta_conStockSuficiente_guardaVenta() {
        VentaRegistroDTO dto = new VentaRegistroDTO();
        dto.setUsuarioId(1L);
        VentaItemDTO item = new VentaItemDTO();
        item.setProductoId(10L);
        item.setCantidad(2);
        dto.setItems(List.of(item));

        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> {
            Venta v = inv.getArgument(0);
            v.setId(99L);
            return v;
        });

        Venta result = ventaService.registrarVenta(dto);

        assertThat(result.getTotal()).isEqualTo(2000.0);
        assertThat(result.getUsuario()).isEqualTo(usuario);
        verify(usuarioService).validarDatosCompletos(usuario);
        verify(usuarioService).validarPuedeRegistrarVenta(usuario);
    }

    @Test
    void registrarVenta_usuarioIncompleto_lanzaExcepcion() {
        VentaRegistroDTO dto = new VentaRegistroDTO();
        dto.setUsuarioId(1L);
        VentaItemDTO item = new VentaItemDTO();
        item.setProductoId(10L);
        item.setCantidad(1);
        dto.setItems(List.of(item));

        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        org.mockito.Mockito.doThrow(new UsuarioIncompletoException("incompleto"))
                .when(usuarioService).validarDatosCompletos(usuario);

        assertThatThrownBy(() -> ventaService.registrarVenta(dto))
                .isInstanceOf(UsuarioIncompletoException.class);
    }

    @Test
    void calcularTotal_listaVacia_retornaCero() {
        assertThat(ventaService.calcularTotal(List.of())).isEqualTo(0.0);
        assertThat(ventaService.calcularTotal(null)).isEqualTo(0.0);
    }

    @Test
    void save_conTotalNulo_asignaCero() {
        Venta venta = new Venta();
        venta.setUsuario(usuario);
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta result = ventaService.save(venta);

        assertThat(result.getTotal()).isEqualTo(0.0);
    }

    @Test
    void findByUsuarioId_retornaVentasDelUsuario() {
        Venta v = new Venta();
        v.setId(1L);
        v.setUsuario(usuario);
        when(ventaRepository.findByUsuarioId(1L)).thenReturn(List.of(v));

        assertThat(ventaService.findByUsuarioId(1L)).hasSize(1);
    }

    @Test
    void findAll_retornaVentas() {
        Venta venta = new Venta();
        when(ventaRepository.findAll()).thenReturn(List.of(venta));

        assertThat(ventaService.findAll()).containsExactly(venta);
    }

    @Test
    void findById_existe_retornaVenta() {
        Venta venta = new Venta();
        when(ventaRepository.findById(1L)).thenReturn(Optional.of(venta));

        assertThat(ventaService.findById(1L)).isSameAs(venta);
    }

    @Test
    void findById_noExiste_retornaNull() {
        when(ventaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(ventaService.findById(99L)).isNull();
    }

    @Test
    void validarStock_productoNoExiste_lanzaExcepcion() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.validarStockDisponible(99L, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Producto no encontrado");
    }

    @Test
    void validarStock_stockNull_lanzaExcepcion() {
        producto.setStock(null);
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto));

        assertThatThrownBy(() -> ventaService.validarStockDisponible(10L, 1))
                .isInstanceOf(StockInsuficienteException.class);
    }

    @Test
    void registrarVenta_usuarioNoExiste_lanzaExcepcion() {
        VentaRegistroDTO dto = new VentaRegistroDTO();
        dto.setUsuarioId(99L);
        dto.setItems(List.of(new VentaItemDTO()));

        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.registrarVenta(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Usuario no encontrado");
    }

    @Test
    void registrarVenta_productoNoExiste_lanzaExcepcion() {
        VentaRegistroDTO dto = new VentaRegistroDTO();
        dto.setUsuarioId(1L);
        VentaItemDTO item = new VentaItemDTO();
        item.setProductoId(99L);
        item.setCantidad(1);
        dto.setItems(List.of(item));

        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.registrarVenta(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Producto no encontrado");
    }

    @Test
    void save_conTotalExplicito_noSobrescribe() {
        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setTotal(1500.0);
        when(ventaRepository.save(venta)).thenReturn(venta);

        assertThat(ventaService.save(venta).getTotal()).isEqualTo(1500.0);
    }

    @Test
    void registrarVenta_productoDesapareceEnSegundaConsulta_lanzaExcepcion() {
        VentaRegistroDTO dto = new VentaRegistroDTO();
        dto.setUsuarioId(1L);
        VentaItemDTO item = new VentaItemDTO();
        item.setProductoId(10L);
        item.setCantidad(1);
        dto.setItems(List.of(item));

        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(10L))
                .thenReturn(Optional.of(producto))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.registrarVenta(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Producto no encontrado");
    }

    @Test
    void registrarVenta_usuarioSinRolValido_lanzaExcepcion() {
        VentaRegistroDTO dto = new VentaRegistroDTO();
        dto.setUsuarioId(1L);
        VentaItemDTO item = new VentaItemDTO();
        item.setProductoId(10L);
        item.setCantidad(1);
        dto.setItems(List.of(item));

        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        org.mockito.Mockito.doThrow(new UsuarioIncompletoException("rol inválido"))
                .when(usuarioService).validarPuedeRegistrarVenta(usuario);

        assertThatThrownBy(() -> ventaService.registrarVenta(dto))
                .isInstanceOf(UsuarioIncompletoException.class);
    }
}
