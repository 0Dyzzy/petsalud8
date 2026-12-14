package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.entity.Producto;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ProductoModelAssembler implements RepresentationModelAssembler<Producto, EntityModel<Producto>> {

    private static final int UMBRAL_STOCK_BAJO = 10;

    @Override
    public EntityModel<Producto> toModel(Producto producto) {
        EntityModel<Producto> model = EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("coleccion"));

        if (producto.getCategoria() != null) {
            model.add(linkTo(methodOn(ProductoController.class)
                    .listarProductosPorCategoria(producto.getCategoria())).withRel("misma-categoria"));
        }
        model.add(linkTo(methodOn(ProductoController.class)
                .listarProductosConStockBajo(UMBRAL_STOCK_BAJO)).withRel("stock-bajo"));
        return model;
    }
}
