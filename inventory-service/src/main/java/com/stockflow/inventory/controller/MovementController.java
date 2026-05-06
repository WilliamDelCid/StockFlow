package com.stockflow.inventory.controller;

import com.stockflow.inventory.dto.ErrorResponse;
import com.stockflow.inventory.dto.MovementRequestDTO;
import com.stockflow.inventory.model.Movement;
import com.stockflow.inventory.service.MovementService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/movements")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Movimientos", description = "Registro de entradas y salidas de inventario")
public class MovementController {

    private final MovementService movementService;

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/v1/movements
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping
    @Operation(
            summary = "Registrar movimiento de stock",
            description = """
                    Registra una entrada (IN) o salida (OUT) de inventario para un producto.

                    - Si type=OUT y quantity > currentStock → responde 422 Unprocessable Entity.
                    - Tras actualizar el stock, si currentStock <= minStock se genera una alerta interna.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Movimiento registrado exitosamente",
                    content = @Content(schema = @Schema(implementation = Movement.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "Stock insuficiente para la salida solicitada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<Movement> registerMovement(
            @Valid @RequestBody MovementRequestDTO request
    ) {
        log.info("POST /api/v1/movements — productId={}, tipo={}, cantidad={}",
                request.getProductId(), request.getType(), request.getQuantity());
        Movement saved = movementService.registerMovement(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/v1/movements/{productId}/history
    // Rate Limiter: máximo 10 peticiones por segundo
    // ─────────────────────────────────────────────────────────────────────────

    @GetMapping("/{productId}/history")
    @RateLimiter(name = "movementHistory")
    @Operation(
            summary = "Historial de movimientos por producto",
            description = """
                    Retorna todos los movimientos de inventario de un producto específico,
                    ordenados por fecha descendente (más reciente primero).

                    Limitado a 10 peticiones por segundo (Rate Limiter).
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Historial obtenido exitosamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "429",
                    description = "Límite de peticiones excedido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<List<Movement>> getMovementHistory(
            @Parameter(description = "ID del producto", example = "1", required = true)
            @PathVariable Long productId
    ) {
        log.debug("GET /api/v1/movements/{}/history", productId);
        List<Movement> history = movementService.getMovementHistory(productId);
        return ResponseEntity.ok(history);
    }
}
