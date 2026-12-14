package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.RecompensaModelAssembler;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.exception.ApiError;
import com.petsalud.backendpetsalud.service.RecompensaService;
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
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas", description = "Gestión de puntos acumulados y canjeados por usuarios")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Autowired
    private RecompensaModelAssembler assembler;

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Agregar recompensa", description = "Asigna una recompensa de puntos a un usuario con la fecha actual.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(
            @Parameter(description = "Identificador del usuario", example = "3") @PathVariable Long usuarioId,
            @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        return ResponseEntity.ok(assembler.toModel(nuevaRecompensa));
    }

    @GetMapping
    @Operation(summary = "Listar recompensas", description = "Devuelve todas las recompensas registradas con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de recompensas"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarTodasLasRecompensas() {
        List<EntityModel<Recompensa>> recompensas = recompensaService.listarTodasLasRecompensas().stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(recompensas,
                linkTo(methodOn(RecompensaController.class).listarTodasLasRecompensas()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener recompensa por id", description = "Devuelve una recompensa con enlaces a su usuario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Recompensa no encontrada", content = @Content)
    })
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(
            @Parameter(description = "Identificador de la recompensa", example = "1") @PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar recompensas por usuario", description = "Devuelve las recompensas de un usuario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de recompensas del usuario"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(
            @Parameter(description = "Identificador del usuario", example = "3") @PathVariable Long usuarioId) {
        List<EntityModel<Recompensa>> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId).stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(recompensas,
                linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel(),
                linkTo(methodOn(RecompensaController.class).listarTodasLasRecompensas()).withRel("coleccion")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar recompensa", description = "Elimina una recompensa por su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Recompensa eliminada"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<Void> eliminarRecompensa(
            @Parameter(description = "Identificador de la recompensa", example = "1") @PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }
}
