package com.stockflow.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Alerta de stock bajo para un producto")
public class StockAlertDTO {

    public enum Severity {
        CRITICAL,
        LOW
    }

    @Schema(description = "ID del producto con alerta", example = "3")
    private Long productId;

    @Schema(description = "Nombre del producto", example = "Teclado Mecánico Corsair K70")
    private String productName;

    @Schema(description = "SKU del producto", example = "ELEC-003")
    private String sku;

    @Schema(description = "Stock actual del producto", example = "0")
    private Integer currentStock;

    @Schema(description = "Stock mínimo requerido", example = "3")
    private Integer minStock;

    @Schema(description = "Severidad de la alerta: CRITICAL (stock=0) o LOW (stock bajo mínimo)",
            example = "CRITICAL")
    private Severity severity;

    @Schema(description = "Mensaje",
            example = "Producto agotado: se requieren al menos 3 unidades")
    private String message;


    public static StockAlertDTO fromProduct(com.stockflow.inventory.model.Product product) {
        Severity severity = (product.getCurrentStock() == 0) ? Severity.CRITICAL : Severity.LOW;
        String message = (severity == Severity.CRITICAL)
                ? String.format("Producto agotado: se requieren al menos %d unidades", product.getMinStock())
                : String.format("Stock bajo (actual: %d, mínimo: %d)", product.getCurrentStock(), product.getMinStock());

        return StockAlertDTO.builder()
                .productId(product.getId())
                .productName(product.getName())
                .sku(product.getSku())
                .currentStock(product.getCurrentStock())
                .minStock(product.getMinStock())
                .severity(severity)
                .message(message)
                .build();
    }
}
