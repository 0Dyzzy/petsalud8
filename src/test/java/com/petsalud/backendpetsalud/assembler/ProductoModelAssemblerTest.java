package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.entity.Producto;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.assertj.core.api.Assertions.assertThat;

class ProductoModelAssemblerTest {

    private final ProductoModelAssembler assembler = new ProductoModelAssembler();

    @Test
    void incluyeMismaCategoriaSiExisteCategoria() {
        Producto producto = Producto.builder().id(1L).nombre("Juguete").categoria("Juguetes").build();

        EntityModel<Producto> model = assembler.toModel(producto);

        assertThat(model.getLink("self").get().getHref()).endsWith("/api/productos/1");
        assertThat(model.getLink("coleccion")).isPresent();
        assertThat(model.getLink("misma-categoria")).isPresent();
        assertThat(model.getLink("misma-categoria").get().getHref()).contains("categoria=Juguetes");
        assertThat(model.getLink("stock-bajo")).isPresent();
    }

    @Test
    void omiteMismaCategoriaSiCategoriaEsNula() {
        Producto producto = Producto.builder().id(1L).nombre("Juguete").categoria(null).build();

        EntityModel<Producto> model = assembler.toModel(producto);

        assertThat(model.getLink("misma-categoria")).isEmpty();
        assertThat(model.getLink("stock-bajo")).isPresent();
    }
}
