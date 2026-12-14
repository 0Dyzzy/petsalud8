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
@Table(name = "citas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "citas", itemRelation = "cita")
@Schema(description = "Cita veterinaria agendada para una mascota")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador de la cita", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Fecha y hora de la cita en formato ISO-8601", example = "2026-12-20T10:30:00")
    private LocalDateTime fechaHora;

    @Schema(description = "Estado de la cita", example = "Agendada", accessMode = Schema.AccessMode.READ_ONLY)
    private String estado;

    @Schema(description = "Motivo de la cita", example = "Control anual y vacunación")
    private String motivo;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    @Schema(description = "Mascota asociada a la cita", accessMode = Schema.AccessMode.READ_ONLY)
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    @Schema(description = "Veterinario asignado a la cita", accessMode = Schema.AccessMode.READ_ONLY)
    private Usuario veterinario;
}
