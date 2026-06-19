package com.minimarket.mapper;

import com.minimarket.dto.common.IdRefDTO;
import com.minimarket.dto.producto.ProductoRequestDTO;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = MapperTestConfiguration.class)
class ProductoMapperTest {

    @Autowired
    private ProductoMapper mapper;

    @Test
    void toResponse_mapeaProducto() {
        Producto producto = productoDemo();

        var dto = mapper.toResponse(producto);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getNombre()).isEqualTo("Arroz");
        assertThat(dto.getPrecio()).isEqualTo(1890.0);
        assertThat(dto.getStock()).isEqualTo(20);
        assertThat(dto.getDescripcion()).isEqualTo("Grano largo");
        assertThat(dto.getCategoria().getNombre()).isEqualTo("Abarrotes");
    }

    @Test
    void toResponse_null_retornaNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void toResponseList_mapeaLista() {
        assertThat(mapper.toResponseList(List.of(productoDemo()))).hasSize(1);
    }

    @Test
    void toResponseList_null_retornaNull() {
        assertThat(mapper.toResponseList(null)).isNull();
    }

    @Test
    void toEntity_mapeaDto() {
        ProductoRequestDTO dto = new ProductoRequestDTO();
        dto.setId(2L);
        dto.setNombre("Atún");
        dto.setPrecio(1290.0);
        dto.setStock(15);
        dto.setDescripcion("En lata");
        dto.setCategoria(new IdRefDTO(1L));

        Producto entity = mapper.toEntity(dto);

        assertThat(entity.getId()).isEqualTo(2L);
        assertThat(entity.getNombre()).isEqualTo("Atún");
        assertThat(entity.getCategoria().getId()).isEqualTo(1L);
    }

    @Test
    void toEntity_null_retornaNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void idRefToCategoria_refInvalido_retornaNull() {
        assertThat(mapper.idRefToCategoria(null)).isNull();
        assertThat(mapper.idRefToCategoria(new IdRefDTO(null))).isNull();
    }

    private static Producto productoDemo() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Abarrotes");

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Arroz");
        producto.setPrecio(1890.0);
        producto.setStock(20);
        producto.setDescripcion("Grano largo");
        producto.setCategoria(categoria);
        return producto;
    }
}
