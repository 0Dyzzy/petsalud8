package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Venta;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class VentaModelAssembler implements RepresentationModelAssembler<Venta, EntityModel<Venta>> {

    @Override
    public EntityModel<Venta> toModel(Venta venta) {
        EntityModel<Venta> model = EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel(),
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("coleccion"));

        if (venta.getUsuario() != null && venta.getUsuario().getId() != null) {
            Long usuarioId = venta.getUsuario().getId();
            model.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
            model.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withRel("por-usuario"));
        }
        List<Producto> productos = venta.getProductos();
        if (productos != null && !productos.isEmpty()) {
            for (Producto producto : productos) {
                if (producto != null && producto.getId() != null) {
                    model.add(linkTo(methodOn(ProductoController.class)
                            .obtenerProductoPorId(producto.getId())).withRel("productos"));
                }
            }
        }
        return model;
    }
}
