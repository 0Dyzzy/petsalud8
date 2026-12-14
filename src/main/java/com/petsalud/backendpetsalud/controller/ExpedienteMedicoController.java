package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.ExpedienteMedicoModelAssembler;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.exception.ApiError;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes Médicos", description = "Gestión de diagnósticos, tratamientos y observaciones")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Autowired
    private ExpedienteMedicoModelAssembler assembler;

    @PostMapping
    @Operation(summary = "Agregar registro al expediente", description = "Crea un registro médico para una mascota asignando la fecha actual y el veterinario indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Mascota o veterinario no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @Parameter(description = "Identificador de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario", example = "2") @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedico registro) {
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro);
        return ResponseEntity.ok(assembler.toModel(nuevoRegistro));
    }

    @GetMapping
    @Operation(summary = "Listar expedientes", description = "Devuelve todos los registros de expedientes médicos con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de expedientes"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarTodosLosRegistros() {
        List<EntityModel<ExpedienteMedico>> registros = expedienteMedicoService.listarTodosLosRegistros().stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(registros,
                linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosRegistros()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener expediente por id", description = "Devuelve un registro del expediente con enlaces a su mascota, veterinario y citas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro encontrado"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Expediente no encontrado", content = @Content)
    })
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(
            @Parameter(description = "Identificador del expediente", example = "1") @PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Listar expedientes por mascota", description = "Devuelve los registros médicos de una mascota.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de expedientes de la mascota"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(
            @Parameter(description = "Identificador de la mascota", example = "1") @PathVariable Long mascotaId) {
        List<EntityModel<ExpedienteMedico>> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId).stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(registros,
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withSelfRel(),
                linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosRegistros()).withRel("coleccion")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar expediente", description = "Elimina un registro del expediente médico.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Registro eliminado"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<Void> eliminarRegistro(
            @Parameter(description = "Identificador del expediente", example = "1") @PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}
