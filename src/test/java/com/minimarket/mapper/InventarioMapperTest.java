package com.minimarket.mapper;

import com.minimarket.dto.common.IdRefDTO;
import com.minimarket.dto.inventario.InventarioRequestDTO;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = MapperTestConfiguration.class)
class InventarioMapperTest {

    @Autowired
    private InventarioMapper mapper;

    @Test
    void toResponse_mapeaInventario() {
        Producto producto = productoDemo();
        Date fecha = new Date();

        Inventario inventario = new Inventario();
        inventario.setId(1L);
        inventario.setProducto(producto);
        inventario.setCantidad(10);
        inventario.setTipoMovimiento("Entrada");
        inventario.setFechaMovimiento(fecha);

        var dto = mapper.toResponse(inventario);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getProducto().getNombre()).isEqualTo("Arroz");
        assertThat(dto.getCantidad()).isEqualTo(10);
        assertThat(dto.getTipoMovimiento()).isEqualTo("Entrada");
        assertThat(dto.getFechaMovimiento()).isEqualTo(fecha);
    }

    @Test
    void toResponse_null_retornaNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void toResponseList_mapeaLista() {
        Inventario inventario = new Inventario();
        inventario.setId(1L);
        inventario.setCantidad(5);
        inventario.setTipoMovimiento("Salida");
        inventario.setFechaMovimiento(new Date());

        assertThat(mapper.toResponseList(List.of(inventario))).hasSize(1);
    }

    @Test
    void toResponseList_null_retornaNull() {
        assertThat(mapper.toResponseList(null)).isNull();
    }

    @Test
    void toEntity_mapeaDto() {
        InventarioRequestDTO dto = new InventarioRequestDTO();
        dto.setId(2L);
        dto.setProducto(new IdRefDTO(3L));
        dto.setCantidad(7);
        dto.setTipoMovimiento("Entrada");
        dto.setFechaMovimiento(new Date());

        Inventario entity = mapper.toEntity(dto);

        assertThat(entity.getId()).isEqualTo(2L);
        assertThat(entity.getProducto().getId()).isEqualTo(3L);
        assertThat(entity.getCantidad()).isEqualTo(7);
        assertThat(entity.getTipoMovimiento()).isEqualTo("Entrada");
    }

    @Test
    void toEntity_null_retornaNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void idRefToProducto_refInvalido_retornaNull() {
        assertThat(mapper.idRefToProducto(null)).isNull();
        assertThat(mapper.idRefToProducto(new IdRefDTO(null))).isNull();
    }

    private static Producto productoDemo() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Abarrotes");

        Producto producto = new Producto();
        producto.setId(2L);
        producto.setNombre("Arroz");
        producto.setPrecio(1000.0);
        producto.setStock(10);
        producto.setCategoria(categoria);
        return producto;
    }
}
