package com.stockflow.inventory.controller;

import com.stockflow.inventory.dto.ErrorResponse;
import com.stockflow.inventory.dto.ProductDTO;
import com.stockflow.inventory.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Productos", description = "Operaciones de consulta del catálogo de productos")
public class ProductController {

    private final ProductService productService;

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/v1/products
    // ─────────────────────────────────────────────────────────────────────────

    @GetMapping
    @Operation(
            summary = "Listar productos",
            description = "Retorna una página de productos con paginación y filtro opcional por categoría."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Página de productos obtenida exitosamente",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<Page<ProductDTO>> getAll(
            @Parameter(description = "Número de página (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Tamaño de la página", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Filtro por categoría (opcional)", example = "ELECTRONICA")
            @RequestParam(required = false) String category
    ) {
        log.debug("GET /api/v1/products — page={}, size={}, category={}", page, size, category);
        Page<ProductDTO> result = productService.getAll(page, size, category);
        return ResponseEntity.ok(result);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/v1/products/{id}
    // ─────────────────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener producto por ID",
            description = "Retorna el detalle de un producto específico."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Producto encontrado",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<ProductDTO> getById(
            @Parameter(description = "ID del producto", example = "1", required = true)
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/products/{}", id);
        ProductDTO product = productService.getById(id);
        return ResponseEntity.ok(product);
    }
}
