package com.stockflow.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos de un producto en el inventario")
public class ProductDTO {

    @Schema(description = "Identificador único del producto", example = "1")
    private Long id;

    @Schema(description = "Código SKU único del producto", example = "ELEC-001")
    private String sku;

    @Schema(description = "Nombre del producto", example = "Laptop Dell Latitude 5540")
    private String name;

    @Schema(description = "Categoría del producto", example = "ELECTRONICA")
    private String category;

    @Schema(description = "Unidades disponibles actualmente", example = "8")
    private Integer currentStock;

    @Schema(description = "Stock mínimo permitido antes de generar alerta", example = "5")
    private Integer minStock;

    @Schema(description = "Precio unitario del producto", example = "1250.00")
    private BigDecimal unitPrice;

    public static ProductDTO fromEntity(com.stockflow.inventory.model.Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .category(product.getCategory())
                .currentStock(product.getCurrentStock())
                .minStock(product.getMinStock())
                .unitPrice(product.getUnitPrice())
                .build();
    }
}
