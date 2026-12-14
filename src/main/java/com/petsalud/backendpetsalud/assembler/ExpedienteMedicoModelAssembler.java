package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ExpedienteMedicoModelAssembler implements RepresentationModelAssembler<ExpedienteMedico, EntityModel<ExpedienteMedico>> {

    @Override
    public EntityModel<ExpedienteMedico> toModel(ExpedienteMedico expediente) {
        EntityModel<ExpedienteMedico> model = EntityModel.of(expediente,
                linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(expediente.getId())).withSelfRel(),
                linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosRegistros()).withRel("coleccion"));

        if (expediente.getMascota() != null && expediente.getMascota().getId() != null) {
            Long mascotaId = expediente.getMascota().getId();
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"));
            model.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withRel("por-mascota"));
            model.add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withRel("citas"));
        }
        if (expediente.getVeterinario() != null && expediente.getVeterinario().getId() != null) {
            Long veterinarioId = expediente.getVeterinario().getId();
            model.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(veterinarioId)).withRel("veterinario"));
        }
        return model;
    }
}
