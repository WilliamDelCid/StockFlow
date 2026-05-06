package com.stockflow.inventory.service;

import com.stockflow.inventory.dto.MovementRequestDTO;
import com.stockflow.inventory.exception.InsufficientStockException;
import com.stockflow.inventory.model.Movement;
import com.stockflow.inventory.model.Movement.MovementType;
import com.stockflow.inventory.model.Product;
import com.stockflow.inventory.repository.MovementRepository;
import com.stockflow.inventory.repository.ProductRepository;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MovementService {

    private final MovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    @Retry(name = "movementService")
    @Transactional
    public Movement registerMovement(MovementRequestDTO request) {
        log.info("Registrando movimiento: productId={}, tipo={}, cantidad={}",
                request.getProductId(), request.getType(), request.getQuantity());

        Product product = productService.findEntityById(request.getProductId());

        if (request.getType() == MovementType.OUT) {
            if (request.getQuantity() > product.getCurrentStock()) {
                throw new InsufficientStockException(
                        product.getId(),
                        request.getQuantity(),
                        product.getCurrentStock()
                );
            }
            product.setCurrentStock(product.getCurrentStock() - request.getQuantity());
            log.info("Salida registrada: producto='{}', nuevo stock={}", product.getName(), product.getCurrentStock());
        } else {
            product.setCurrentStock(product.getCurrentStock() + request.getQuantity());
            log.info("Entrada registrada: producto='{}', nuevo stock={}", product.getName(), product.getCurrentStock());
        }

        productRepository.save(product);

        if (product.getCurrentStock() <= product.getMinStock()) {
            log.warn("ALERTA: producto '{}' (ID={}) tiene stock bajo: actual={}, mínimo={}",
                    product.getName(), product.getId(), product.getCurrentStock(), product.getMinStock());
        }

        Movement movement = Movement.builder()
                .productId(request.getProductId())
                .type(request.getType())
                .quantity(request.getQuantity())
                .reason(request.getReason())
                .timestamp(LocalDateTime.now())
                .build();

        return movementRepository.save(movement);
    }

    @Transactional(readOnly = true)
    public List<Movement> getMovementHistory(Long productId) {
        productService.findEntityById(productId);
        log.debug("Consultando historial de movimientos para productId={}", productId);
        return movementRepository.findByProductIdOrderByTimestampDesc(productId);
    }
}
