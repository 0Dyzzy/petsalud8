package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.Notificacion;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class NotificacionModelAssembler implements RepresentationModelAssembler<Notificacion, EntityModel<Notificacion>> {

    @Override
    public EntityModel<Notificacion> toModel(Notificacion notificacion) {
        EntityModel<Notificacion> model = EntityModel.of(notificacion,
                linkTo(methodOn(NotificacionController.class).obtenerNotificacionPorId(notificacion.getId())).withSelfRel(),
                linkTo(methodOn(NotificacionController.class).listarTodasLasNotificaciones()).withRel("coleccion"));

        if (notificacion.getUsuario() != null && notificacion.getUsuario().getId() != null) {
            Long usuarioId = notificacion.getUsuario().getId();
            model.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
            model.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withRel("por-usuario"));
            model.add(linkTo(methodOn(NotificacionController.class)
                    .listarNotificacionesNoLeidas(usuarioId)).withRel("no-leidas"));
        }
        if (!Boolean.TRUE.equals(notificacion.getLeida())) {
            model.add(linkTo(methodOn(NotificacionController.class)
                    .marcarComoLeida(notificacion.getId())).withRel("marcar-leida"));
        }
        return model;
    }
}
