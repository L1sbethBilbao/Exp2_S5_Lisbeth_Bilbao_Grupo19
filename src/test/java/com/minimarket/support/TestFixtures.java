package com.minimarket.support;

import com.minimarket.dto.venta.VentaItemDTO;
import com.minimarket.dto.venta.VentaRegistroDTO;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.security.constants.SecurityRoles;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class TestFixtures {

    public static Rol rol(String nombre) {
        Rol rol = new Rol();
        rol.setNombre(nombre);
        return rol;
    }

    public static Rol rolCliente() {
        Rol cliente = rol(SecurityRoles.CLIENTE);
        cliente.setId(1L);
        return cliente;
    }

    public static Usuario usuarioClienteCompleto() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");
        usuario.setNombre("Lisbeth");
        usuario.setApellido("Bilbao");
        usuario.setEmail("cliente1@minimarket.cl");
        usuario.setDireccion("Av. Principal 100");
        usuario.setRoles(new HashSet<>(Set.of(rolCliente())));
        return usuario;
    }

    public static Producto productoConStock(long id, String nombre, double precio, int stock) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre(nombre);
        producto.setPrecio(precio);
        producto.setStock(stock);
        return producto;
    }

    public static Producto productoArrozConStock(int stock) {
        return productoConStock(10L, "Arroz", 1000.0, stock);
    }

    public static VentaRegistroDTO ventaRegistro(long usuarioId, long productoId, int cantidad) {
        VentaRegistroDTO dto = new VentaRegistroDTO();
        dto.setUsuarioId(usuarioId);
        VentaItemDTO item = new VentaItemDTO();
        item.setProductoId(productoId);
        item.setCantidad(cantidad);
        dto.setItems(List.of(item));
        return dto;
    }

    public static Inventario inventarioEntrada(Producto producto, int cantidad) {
        Inventario inventario = new Inventario();
        inventario.setProducto(producto);
        inventario.setCantidad(cantidad);
        inventario.setTipoMovimiento("Entrada");
        inventario.setFechaMovimiento(new Date());
        return inventario;
    }

    public static Inventario inventarioSalida(Producto producto, int cantidad) {
        Inventario inventario = new Inventario();
        inventario.setProducto(producto);
        inventario.setCantidad(cantidad);
        inventario.setTipoMovimiento("Salida");
        inventario.setFechaMovimiento(new Date());
        return inventario;
    }

    private TestFixtures() {
    }
}
