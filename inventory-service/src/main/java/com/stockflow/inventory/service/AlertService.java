package com.stockflow.inventory.service;

import com.stockflow.inventory.dto.StockAlertDTO;
import com.stockflow.inventory.repository.ProductRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final ProductRepository productRepository;

    @CircuitBreaker(name = "alertService", fallbackMethod = "getAlertsFallback")
    @Transactional(readOnly = true)
    public List<StockAlertDTO> getAlerts() {
        log.debug("Consultando alertas de stock bajo");
        return productRepository.findProductsWithLowStock()
                .stream()
                .map(StockAlertDTO::fromProduct)
                .collect(Collectors.toList());
    }

    public List<StockAlertDTO> getAlertsFallback(Throwable throwable) {
        log.error("Circuit Breaker activo para AlertService. Fallback activado. Causa: {}", throwable.getMessage());
        StockAlertDTO fallbackAlert = StockAlertDTO.builder()
                .productId(0L)
                .productName("SISTEMA")
                .sku("N/A")
                .currentStock(0)
                .minStock(0)
                .severity(StockAlertDTO.Severity.CRITICAL)
                .message("Servicio de alertas temporalmente no disponible. " +
                         "El circuito está abierto debido a fallos repetidos. " +
                         "Por favor, intente nuevamente en unos momentos.")
                .build();
        return Collections.singletonList(fallbackAlert);
    }
}
