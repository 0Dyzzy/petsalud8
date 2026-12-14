package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.CitaModelAssembler;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.exception.ApiError;
import com.petsalud.backendpetsalud.service.CitaService;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Agendamiento y seguimiento de citas veterinarias")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private CitaModelAssembler assembler;

    @PostMapping
    @Operation(summary = "Agendar cita", description = "Crea una cita en estado 'Agendada' para una mascota y un veterinario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita agendada"),
            @ApiResponse(responseCode = "400", description = "Parámetros inválidos o fecha con formato incorrecto", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Mascota o veterinario no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EntityModel<Cita>> agendarCita(
            @Parameter(description = "Identificador de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario", example = "2") @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora en formato ISO-8601", example = "2026-12-20T10:30:00") @RequestParam String fechaHora,
            @Parameter(description = "Motivo de la cita", example = "Control anual") @RequestParam String motivo) {
        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        return ResponseEntity.ok(assembler.toModel(nuevaCita));
    }

    @GetMapping
    @Operation(summary = "Listar citas", description = "Devuelve todas las citas registradas con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de citas"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarTodasLasCitas() {
        List<EntityModel<Cita>> citas = citaService.listarTodasLasCitas().stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(citas,
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cita por id", description = "Devuelve una cita con enlaces a mascota, veterinario y transiciones de estado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content)
    })
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(
            @Parameter(description = "Identificador de la cita", example = "1") @PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de cita", description = "Cambia el estado de una cita (por ejemplo Agendada, Completada o Cancelada).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(
            @Parameter(description = "Identificador de la cita", example = "1") @PathVariable Long id,
            @Parameter(description = "Nuevo estado de la cita", example = "Completada") @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(assembler.toModel(citaActualizada));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar cita", description = "Elimina físicamente la cita indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cita eliminada"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<Void> cancelarCita(
            @Parameter(description = "Identificador de la cita", example = "1") @PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Listar citas por mascota", description = "Devuelve las citas de una mascota.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de citas de la mascota"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorMascota(
            @Parameter(description = "Identificador de la mascota", example = "1") @PathVariable Long mascotaId) {
        List<EntityModel<Cita>> citas = citaService.listarCitasPorMascota(mascotaId).stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(citas,
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("coleccion")));
    }

    @GetMapping("/veterinario/{veterinarioId}")
    @Operation(summary = "Listar citas por veterinario", description = "Devuelve las citas asignadas a un veterinario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de citas del veterinario"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorVeterinario(
            @Parameter(description = "Identificador del veterinario", example = "2") @PathVariable Long veterinarioId) {
        List<EntityModel<Cita>> citas = citaService.listarCitasPorVeterinario(veterinarioId).stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(citas,
                linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId)).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("coleccion")));
    }

    @GetMapping("/entre-fechas")
    @Operation(summary = "Listar citas entre fechas", description = "Devuelve las citas cuya fechaHora está entre dos instantes ISO-8601.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de citas en el rango"),
            @ApiResponse(responseCode = "400", description = "Fechas con formato inválido", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasEntreFechas(
            @Parameter(description = "Fecha y hora inicial ISO-8601", example = "2026-01-01T00:00:00") @RequestParam String inicio,
            @Parameter(description = "Fecha y hora final ISO-8601", example = "2026-12-31T23:59:59") @RequestParam String fin) {
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<EntityModel<Cita>> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed).stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(citas,
                linkTo(methodOn(CitaController.class).listarCitasEntreFechas(inicio, fin)).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("coleccion")));
    }
}
