package com.petsalud.backendpetsalud.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Cuerpo uniforme de respuesta para errores de la API")
public class ApiError {

    @Schema(description = "Fecha y hora del error", example = "2026-12-20T10:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "Código de estado HTTP", example = "404")
    private int status;

    @Schema(description = "Nombre del estado HTTP", example = "Not Found")
    private String error;

    @Schema(description = "Detalle del error", example = "Mascota no encontrada")
    private String message;

    @Schema(description = "Ruta solicitada", example = "/api/citas")
    private String path;
}
