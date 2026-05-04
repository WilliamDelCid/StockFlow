package com.stockflow.inventory.dto;

import com.stockflow.inventory.model.Movement.MovementType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para registrar un movimiento de stock")
public class MovementRequestDTO {

    @NotNull(message = "El ID del producto es obligatorio")
    @Schema(description = "ID del producto afectado", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;

    @NotNull(message = "El tipo de movimiento es obligatorio (IN o OUT)")
    @Schema(description = "Tipo de movimiento: IN (entrada) o OUT (salida)",
            example = "OUT",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private MovementType type;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    @Schema(description = "Cantidad de unidades a mover (mínimo 1)", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantity;

    @NotBlank(message = "El motivo del movimiento no puede estar vacío")
    @Schema(description = "Motivo o justificación del movimiento",
            example = "Venta al cliente #1234",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String reason;
}
