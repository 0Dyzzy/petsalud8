package com.petsalud.backendpetsalud.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Entity
@Table(name = "expedientes_medicos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "expedientes", itemRelation = "expediente")
@Schema(description = "Registro del expediente médico de una mascota")
public class ExpedienteMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador del expediente", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Fecha de creación del registro (asignada por el servidor)", example = "2026-12-20T11:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fecha;

    @Schema(description = "Descripción de la consulta", example = "Revisión general")
    private String descripcion;

    @Schema(description = "Diagnóstico veterinario", example = "Sano")
    private String diagnostico;

    @Schema(description = "Tratamiento indicado", example = "Ninguno")
    private String tratamiento;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    @Schema(description = "Mascota del expediente", accessMode = Schema.AccessMode.READ_ONLY)
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    @Schema(description = "Veterinario responsable", accessMode = Schema.AccessMode.READ_ONLY)
    private Usuario veterinario;
}
