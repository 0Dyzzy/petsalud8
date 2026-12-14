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
@Table(name = "notificaciones")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "notificaciones", itemRelation = "notificacion")
@Schema(description = "Notificación enviada a un usuario")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador de la notificación", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Mensaje de la notificación", example = "Recordatorio de cita")
    private String mensaje;

    @Schema(description = "Tipo de notificación", example = "Recordatorio")
    private String tipo;

    @Schema(description = "Fecha de envío (asignada por el servidor)", example = "2026-12-20T09:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fecha;

    @Schema(description = "Indica si la notificación fue leída", example = "false", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean leida;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @Schema(description = "Usuario destinatario", accessMode = Schema.AccessMode.READ_ONLY)
    private Usuario usuario;
}
