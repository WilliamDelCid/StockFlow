package com.stockflow.inventory.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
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
@Schema(description = "Respuesta de error estándar de la API")
public class ErrorResponse {

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Fecha y hora del error", example = "2025-05-06T10:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "Código HTTP del error", example = "404")
    private int status;

    @Schema(description = "Descripción del tipo de error HTTP", example = "Not Found")
    private String error;

    @Schema(description = "Mensaje descriptivo del error", example = "Producto con ID 99 no encontrado")
    private String message;

    @Schema(description = "Ruta del endpoint que generó el error", example = "/api/v1/products/99")
    private String path;
}
