package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.Cita;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class CitaModelAssembler implements RepresentationModelAssembler<Cita, EntityModel<Cita>> {

    @Override
    public EntityModel<Cita> toModel(Cita cita) {
        EntityModel<Cita> model = EntityModel.of(cita,
                linkTo(methodOn(CitaController.class).obtenerCitaPorId(cita.getId())).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("coleccion"));

        if (cita.getMascota() != null && cita.getMascota().getId() != null) {
            Long mascotaId = cita.getMascota().getId();
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"));
            model.add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withRel("por-mascota"));
            model.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withRel("expedientes"));
        }
        if (cita.getVeterinario() != null && cita.getVeterinario().getId() != null) {
            Long veterinarioId = cita.getVeterinario().getId();
            model.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(veterinarioId)).withRel("veterinario"));
            model.add(linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId)).withRel("por-veterinario"));
        }

        String estado = cita.getEstado();
        boolean activa = estado == null
                || (!"cancelada".equalsIgnoreCase(estado) && !"completada".equalsIgnoreCase(estado));
        if (activa) {
            model.add(linkTo(methodOn(CitaController.class)
                    .actualizarEstadoCita(cita.getId(), "Completada")).withRel("actualizar-estado"));
            model.add(linkTo(methodOn(CitaController.class)
                    .cancelarCita(cita.getId())).withRel("cancelar"));
        }
        return model;
    }
}
