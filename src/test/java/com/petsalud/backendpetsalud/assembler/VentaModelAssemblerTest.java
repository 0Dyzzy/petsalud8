package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class VentaModelAssemblerTest {

    private final VentaModelAssembler assembler = new VentaModelAssembler();

    @Test
    void construyeEnlacesDeVentaConProductos() {
        Venta venta = Venta.builder()
                .id(7L)
                .usuario(Usuario.builder().id(3L).build())
                .productos(List.of(Producto.builder().id(1L).build(), Producto.builder().id(2L).build()))
                .build();

        EntityModel<Venta> model = assembler.toModel(venta);

        assertThat(model.getLink("self").get().getHref()).endsWith("/api/ventas/7");
        assertThat(model.getLink("coleccion")).isPresent();
        assertThat(model.getLink("usuario")).isPresent();
        assertThat(model.getLink("por-usuario")).isPresent();
        assertThat(model.getLinks("productos")).hasSize(2);
    }

    @Test
    void manejaUsuarioYProductosNulos() {
        Venta venta = Venta.builder().id(7L).usuario(null).productos(null).build();

        EntityModel<Venta> model = assembler.toModel(venta);

        assertThat(model.getLink("usuario")).isEmpty();
        assertThat(model.getLinks("productos")).isEmpty();
    }

    @Test
    void omiteProductosConIdNulo() {
        Venta venta = Venta.builder().id(7L).productos(List.of(Producto.builder().build())).build();

        EntityModel<Venta> model = assembler.toModel(venta);

        assertThat(model.getLinks("productos")).isEmpty();
    }
}
