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
@Table(name = "recompensas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "recompensas", itemRelation = "recompensa")
@Schema(description = "Recompensa de puntos otorgada a un usuario")
public class Recompensa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador de la recompensa", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Puntos otorgados", example = "10")
    private Integer puntos;

    @Schema(description = "Descripción de la recompensa", example = "Compra de productos")
    private String descripcion;

    @Schema(description = "Fecha de asignación (asignada por el servidor)", example = "2026-12-20T12:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fecha;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @Schema(description = "Usuario beneficiario", accessMode = Schema.AccessMode.READ_ONLY)
    private Usuario usuario;
}
