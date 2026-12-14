package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.Usuario;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UsuarioModelAssembler implements RepresentationModelAssembler<Usuario, EntityModel<Usuario>> {

    @Override
    public EntityModel<Usuario> toModel(Usuario usuario) {
        EntityModel<Usuario> model = EntityModel.of(usuario,
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuario.getId())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("coleccion"));

        if (usuario.getId() != null) {
            Long id = usuario.getId();
            model.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(id)).withRel("mascotas"));
            model.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(id)).withRel("ventas"));
            model.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(id)).withRel("recompensas"));
            model.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(id)).withRel("notificaciones"));
        }
        return model;
    }
}
