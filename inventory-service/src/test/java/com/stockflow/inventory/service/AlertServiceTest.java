package com.stockflow.inventory.service;

import com.stockflow.inventory.dto.StockAlertDTO;
import com.stockflow.inventory.dto.StockAlertDTO.Severity;
import com.stockflow.inventory.model.Product;
import com.stockflow.inventory.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AlertService — Tests unitarios")
class AlertServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private AlertService alertService;

    private Product criticalProduct;
    private Product lowProduct;

    @BeforeEach
    void setUp() {
        // Producto CRITICAL: stock = 0
        criticalProduct = Product.builder()
                .id(1L).sku("ELEC-003").name("Teclado Mecánico").category("ELECTRONICA")
                .currentStock(0).minStock(3).unitPrice(new BigDecimal("120.00"))
                .build();

        // Producto LOW: 0 < stock <= minStock
        lowProduct = Product.builder()
                .id(2L).sku("ELEC-002").name("Monitor LG").category("ELECTRONICA")
                .currentStock(3).minStock(5).unitPrice(new BigDecimal("450.00"))
                .build();
    }

    // ─── getAlerts ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAlerts → retorna alertas CRITICAL y LOW correctamente")
    void getAlerts_returnsCorrectAlerts() {
        when(productRepository.findProductsWithLowStock())
                .thenReturn(List.of(criticalProduct, lowProduct));

        List<StockAlertDTO> result = alertService.getAlerts();

        assertThat(result).hasSize(2);

        StockAlertDTO critical = result.stream()
                .filter(a -> a.getSeverity() == Severity.CRITICAL).findFirst().orElseThrow();
        assertThat(critical.getProductId()).isEqualTo(1L);
        assertThat(critical.getCurrentStock()).isEqualTo(0);
        assertThat(critical.getMessage()).contains("agotado");

        StockAlertDTO low = result.stream()
                .filter(a -> a.getSeverity() == Severity.LOW).findFirst().orElseThrow();
        assertThat(low.getProductId()).isEqualTo(2L);
        assertThat(low.getCurrentStock()).isEqualTo(3);
        assertThat(low.getMessage()).contains("bajo");

        verify(productRepository).findProductsWithLowStock();
    }

    @Test
    @DisplayName("getAlerts sin productos con stock bajo → retorna lista vacía")
    void getAlerts_noLowStockProducts_returnsEmptyList() {
        when(productRepository.findProductsWithLowStock()).thenReturn(Collections.emptyList());

        List<StockAlertDTO> result = alertService.getAlerts();

        assertThat(result).isEmpty();
        verify(productRepository).findProductsWithLowStock();
    }

    @Test
    @DisplayName("getAlerts con producto CRITICAL → severity es CRITICAL y stock = 0")
    void getAlerts_criticalProduct_correctSeverityAndStock() {
        when(productRepository.findProductsWithLowStock()).thenReturn(List.of(criticalProduct));

        List<StockAlertDTO> result = alertService.getAlerts();

        assertThat(result).hasSize(1);
        StockAlertDTO alert = result.get(0);
        assertThat(alert.getSeverity()).isEqualTo(Severity.CRITICAL);
        assertThat(alert.getCurrentStock()).isZero();
        assertThat(alert.getSku()).isEqualTo("ELEC-003");
    }

    @Test
    @DisplayName("getAlerts con producto LOW → severity es LOW y stock > 0")
    void getAlerts_lowProduct_correctSeverityAndStock() {
        when(productRepository.findProductsWithLowStock()).thenReturn(List.of(lowProduct));

        List<StockAlertDTO> result = alertService.getAlerts();

        assertThat(result).hasSize(1);
        StockAlertDTO alert = result.get(0);
        assertThat(alert.getSeverity()).isEqualTo(Severity.LOW);
        assertThat(alert.getCurrentStock()).isPositive();
    }

    // ─── getAlertsFallback ────────────────────────────────────────────────────

    @Test
    @DisplayName("getAlertsFallback → retorna lista con alerta de sistema")
    void getAlertsFallback_returnsFallbackAlert() {
        RuntimeException cause = new RuntimeException("Base de datos no disponible");

        List<StockAlertDTO> result = alertService.getAlertsFallback(cause);

        assertThat(result).hasSize(1);
        StockAlertDTO fallback = result.get(0);
        assertThat(fallback.getSeverity()).isEqualTo(Severity.CRITICAL);
        assertThat(fallback.getProductName()).isEqualTo("SISTEMA");
        assertThat(fallback.getMessage()).contains("no disponible");
        assertThat(fallback.getProductId()).isEqualTo(0L);
    }

    @Test
    @DisplayName("getAlertsFallback con distintas excepciones → siempre retorna alerta de sistema")
    void getAlertsFallback_anyException_returnsSystemAlert() {
        List<StockAlertDTO> result1 = alertService.getAlertsFallback(new RuntimeException("Error DB"));
        List<StockAlertDTO> result2 = alertService.getAlertsFallback(new IllegalStateException("Circuit open"));

        assertThat(result1).hasSize(1);
        assertThat(result2).hasSize(1);
        assertThat(result1.get(0).getSku()).isEqualTo("N/A");
        assertThat(result2.get(0).getSku()).isEqualTo("N/A");
    }
}
