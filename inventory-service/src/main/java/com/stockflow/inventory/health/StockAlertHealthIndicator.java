package com.stockflow.inventory.health;

import com.stockflow.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;


@Component("stockAlert")
@RequiredArgsConstructor
@Slf4j
public class StockAlertHealthIndicator implements HealthIndicator {

    private static final double CRITICAL_THRESHOLD_PERCENT = 20.0;

    private final ProductRepository productRepository;

    @Override
    public Health health() {
        try {
            long total = productRepository.count();
            long critical = productRepository.countProductsWithCriticalStock();

            if (total == 0) {
                return Health.up()
                        .withDetail("message", "No hay productos registrados en el inventario")
                        .withDetail("totalProducts", 0)
                        .withDetail("criticalStock", 0)
                        .withDetail("criticalPercent", "0.00%")
                        .build();
            }

            double criticalPercent = (double) critical / total * 100.0;
            boolean isHealthy = criticalPercent <= CRITICAL_THRESHOLD_PERCENT;

            String status = String.format("%.2f%% de productos con stock crítico (umbral: %.0f%%)",
                    criticalPercent, CRITICAL_THRESHOLD_PERCENT);

            log.debug("StockAlert health: total={}, críticos={}, porcentaje={}%", total, critical, criticalPercent);

            if (isHealthy) {
                return Health.up()
                        .withDetail("message", "Inventario saludable — " + status)
                        .withDetail("totalProducts", total)
                        .withDetail("criticalStock", critical)
                        .withDetail("criticalPercent", String.format("%.2f%%", criticalPercent))
                        .withDetail("threshold", CRITICAL_THRESHOLD_PERCENT + "%")
                        .build();
            } else {
                log.warn("Inventario en estado DOWN: {}% de productos con stock crítico (umbral: {}%)",
                        String.format("%.2f", criticalPercent), CRITICAL_THRESHOLD_PERCENT);
                return Health.down()
                        .withDetail("message", "ALERTA: " + status + " — Requiere atención inmediata")
                        .withDetail("totalProducts", total)
                        .withDetail("criticalStock", critical)
                        .withDetail("criticalPercent", String.format("%.2f%%", criticalPercent))
                        .withDetail("threshold", CRITICAL_THRESHOLD_PERCENT + "%")
                        .build();
            }

        } catch (Exception ex) {
            log.error("Error al evaluar la salud del inventario: {}", ex.getMessage(), ex);
            return Health.down()
                    .withDetail("message", "Error al consultar el estado del inventario")
                    .withException(ex)
                    .build();
        }
    }
}
