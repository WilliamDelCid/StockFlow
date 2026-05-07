package com.stockflow.inventory.controller;

import com.stockflow.inventory.dto.ErrorResponse;
import com.stockflow.inventory.dto.StockAlertDTO;
import com.stockflow.inventory.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Alertas", description = "Consulta de alertas de stock por debajo del mínimo")
public class AlertController {

    private final AlertService alertService;

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/v1/alerts
    // ─────────────────────────────────────────────────────────────────────────

    @GetMapping
    @Operation(
            summary = "Obtener alertas de stock bajo",
            description = """
                    Retorna la lista de productos con stock actual menor o igual al mínimo.

                    Severidad de alerta:
                    - **CRITICAL**: currentStock == 0 (producto agotado)
                    - **LOW**: 0 < currentStock <= minStock (stock por debajo del mínimo)

                    Incluye Circuit Breaker: si el servicio falla repetidamente, retorna
                    una alerta de sistema indicando que el servicio no está disponible.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de alertas obtenida exitosamente (puede estar vacía si no hay alertas)",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = StockAlertDTO.class)))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<List<StockAlertDTO>> getAlerts() {
        log.debug("GET /api/v1/alerts");
        List<StockAlertDTO> alerts = alertService.getAlerts();
        return ResponseEntity.ok(alerts);
    }
}
