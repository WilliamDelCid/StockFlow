package com.stockflow.inventory.service;

import com.stockflow.inventory.dto.MovementRequestDTO;
import com.stockflow.inventory.exception.InsufficientStockException;
import com.stockflow.inventory.exception.ProductNotFoundException;
import com.stockflow.inventory.model.Movement;
import com.stockflow.inventory.model.Movement.MovementType;
import com.stockflow.inventory.model.Product;
import com.stockflow.inventory.repository.MovementRepository;
import com.stockflow.inventory.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovementService — Tests unitarios")
class MovementServiceTest {

    @Mock
    private MovementRepository movementRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private MovementService movementService;

    private Product productWithStock;

    @BeforeEach
    void setUp() {
        productWithStock = Product.builder()
                .id(1L).sku("ELEC-001").name("Laptop Dell").category("ELECTRONICA")
                .currentStock(10).minStock(3).unitPrice(new BigDecimal("1250.00"))
                .build();
    }

    // ─── registerMovement — tipo IN ───────────────────────────────────────────

    @Test
    @DisplayName("registerMovement tipo IN → incrementa el stock y persiste el movimiento")
    void registerMovement_typeIN_incrementsStock() {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(1L).type(MovementType.IN).quantity(5).reason("Compra de proveedor")
                .build();

        Movement savedMovement = Movement.builder()
                .id(1L).productId(1L).type(MovementType.IN)
                .quantity(5).reason("Compra de proveedor").timestamp(LocalDateTime.now())
                .build();

        when(productService.findEntityById(1L)).thenReturn(productWithStock);
        when(productRepository.save(any(Product.class))).thenReturn(productWithStock);
        when(movementRepository.save(any(Movement.class))).thenReturn(savedMovement);

        Movement result = movementService.registerMovement(request);

        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo(MovementType.IN);
        assertThat(result.getQuantity()).isEqualTo(5);
        // Stock debe incrementarse: 10 + 5 = 15
        assertThat(productWithStock.getCurrentStock()).isEqualTo(15);
        verify(productRepository).save(productWithStock);
        verify(movementRepository).save(any(Movement.class));
    }

    // ─── registerMovement — tipo OUT con stock suficiente ─────────────────────

    @Test
    @DisplayName("registerMovement tipo OUT con stock suficiente → decrementa el stock")
    void registerMovement_typeOUT_sufficientStock_decrementsStock() {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(1L).type(MovementType.OUT).quantity(3).reason("Venta al cliente")
                .build();

        Movement savedMovement = Movement.builder()
                .id(2L).productId(1L).type(MovementType.OUT)
                .quantity(3).reason("Venta al cliente").timestamp(LocalDateTime.now())
                .build();

        when(productService.findEntityById(1L)).thenReturn(productWithStock);
        when(productRepository.save(any(Product.class))).thenReturn(productWithStock);
        when(movementRepository.save(any(Movement.class))).thenReturn(savedMovement);

        Movement result = movementService.registerMovement(request);

        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo(MovementType.OUT);
        // Stock debe decrementarse: 10 - 3 = 7
        assertThat(productWithStock.getCurrentStock()).isEqualTo(7);
        verify(productRepository).save(productWithStock);
        verify(movementRepository).save(any(Movement.class));
    }

    // ─── registerMovement — tipo OUT con stock insuficiente ───────────────────

    @Test
    @DisplayName("registerMovement tipo OUT con stock insuficiente → lanza InsufficientStockException")
    void registerMovement_typeOUT_insufficientStock_throwsException() {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(1L).type(MovementType.OUT).quantity(50) // más que stock disponible (10)
                .reason("Venta masiva").build();

        when(productService.findEntityById(1L)).thenReturn(productWithStock);

        assertThatThrownBy(() -> movementService.registerMovement(request))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("50")   // cantidad solicitada
                .hasMessageContaining("10");  // stock disponible

        // No se debe persistir nada
        verify(productRepository, never()).save(any());
        verify(movementRepository, never()).save(any());
    }

    @Test
    @DisplayName("registerMovement tipo OUT cantidad exacta al stock → permite la operación")
    void registerMovement_typeOUT_exactStock_succeeds() {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(1L).type(MovementType.OUT).quantity(10) // igual al stock
                .reason("Liquidación").build();

        Movement savedMovement = Movement.builder().id(3L).productId(1L)
                .type(MovementType.OUT).quantity(10).reason("Liquidación")
                .timestamp(LocalDateTime.now()).build();

        when(productService.findEntityById(1L)).thenReturn(productWithStock);
        when(productRepository.save(any(Product.class))).thenReturn(productWithStock);
        when(movementRepository.save(any(Movement.class))).thenReturn(savedMovement);

        Movement result = movementService.registerMovement(request);

        assertThat(result).isNotNull();
        assertThat(productWithStock.getCurrentStock()).isEqualTo(0);
    }

    // ─── registerMovement — producto inexistente ──────────────────────────────

    @Test
    @DisplayName("registerMovement con productId inexistente → lanza ProductNotFoundException")
    void registerMovement_nonExistingProduct_throwsException() {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(999L).type(MovementType.IN).quantity(5).reason("Compra")
                .build();

        when(productService.findEntityById(999L))
                .thenThrow(new ProductNotFoundException(999L));

        assertThatThrownBy(() -> movementService.registerMovement(request))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("999");
    }

    // ─── getMovementHistory ───────────────────────────────────────────────────

    @Test
    @DisplayName("getMovementHistory → retorna lista de movimientos ordenada")
    void getMovementHistory_returnsMovements() {
        Movement m1 = Movement.builder().id(1L).productId(1L).type(MovementType.IN)
                .quantity(5).reason("Compra").timestamp(LocalDateTime.now().minusDays(2)).build();
        Movement m2 = Movement.builder().id(2L).productId(1L).type(MovementType.OUT)
                .quantity(2).reason("Venta").timestamp(LocalDateTime.now()).build();

        when(productService.findEntityById(1L)).thenReturn(productWithStock);
        when(movementRepository.findByProductIdOrderByTimestampDesc(1L)).thenReturn(List.of(m2, m1));

        List<Movement> result = movementService.getMovementHistory(1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(2L); // más reciente primero
        verify(movementRepository).findByProductIdOrderByTimestampDesc(1L);
    }
}
