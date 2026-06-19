package com.minimarket.mapper;

import com.minimarket.dto.categoria.CategoriaRequestDTO;
import com.minimarket.entity.Categoria;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = MapperTestConfiguration.class)
class CategoriaMapperTest {

    @Autowired
    private CategoriaMapper mapper;

    @Test
    void toResponse_mapeaCategoria() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        var dto = mapper.toResponse(categoria);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getNombre()).isEqualTo("Bebidas");
    }

    @Test
    void toResponse_null_retornaNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void toResponseList_mapeaLista() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        assertThat(mapper.toResponseList(List.of(categoria))).hasSize(1);
    }

    @Test
    void toResponseList_null_retornaNull() {
        assertThat(mapper.toResponseList(null)).isNull();
    }

    @Test
    void toEntity_mapeaDto() {
        CategoriaRequestDTO dto = new CategoriaRequestDTO();
        dto.setId(2L);
        dto.setNombre("Abarrotes");

        Categoria entity = mapper.toEntity(dto);

        assertThat(entity.getId()).isEqualTo(2L);
        assertThat(entity.getNombre()).isEqualTo("Abarrotes");
        assertThat(entity.getProductos()).isNull();
    }

    @Test
    void toEntity_null_retornaNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }
}
