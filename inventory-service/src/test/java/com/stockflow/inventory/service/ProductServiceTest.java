package com.stockflow.inventory.service;

import com.stockflow.inventory.dto.ProductDTO;
import com.stockflow.inventory.exception.ProductNotFoundException;
import com.stockflow.inventory.model.Product;
import com.stockflow.inventory.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService — Tests unitarios")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        product1 = Product.builder()
                .id(1L).sku("ELEC-001").name("Laptop Dell").category("ELECTRONICA")
                .currentStock(8).minStock(5).unitPrice(new BigDecimal("1250.00"))
                .build();

        product2 = Product.builder()
                .id(2L).sku("OFIC-001").name("Silla Ergonómica").category("OFICINA")
                .currentStock(2).minStock(3).unitPrice(new BigDecimal("850.00"))
                .build();
    }

    // ─── getAll ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAll sin categoría → retorna página de todos los productos")
    void getAll_withoutCategory_returnsAllProducts() {
        List<Product> products = List.of(product1, product2);
        Page<Product> page = new PageImpl<>(products);
        when(productRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<ProductDTO> result = productService.getAll(0, 10, null);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent().get(0).getSku()).isEqualTo("ELEC-001");
        verify(productRepository).findAll(any(Pageable.class));
        verify(productRepository, never()).findByCategoryIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    @DisplayName("getAll con categoría → filtra por categoría")
    void getAll_withCategory_filtersResults() {
        Page<Product> page = new PageImpl<>(List.of(product1));
        when(productRepository.findByCategoryIgnoreCase(eq("ELECTRONICA"), any(Pageable.class))).thenReturn(page);

        Page<ProductDTO> result = productService.getAll(0, 10, "ELECTRONICA");

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getCategory()).isEqualTo("ELECTRONICA");
        verify(productRepository).findByCategoryIgnoreCase(eq("ELECTRONICA"), any(Pageable.class));
        verify(productRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("getAll con categoría en blanco → retorna todos los productos")
    void getAll_withBlankCategory_returnsAllProducts() {
        Page<Product> page = new PageImpl<>(List.of(product1, product2));
        when(productRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<ProductDTO> result = productService.getAll(0, 10, "   ");

        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(productRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("getAll → mapeo correcto de campos en DTO")
    void getAll_correctFieldMapping() {
        Page<Product> page = new PageImpl<>(List.of(product1));
        when(productRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<ProductDTO> result = productService.getAll(0, 10, null);
        ProductDTO dto = result.getContent().get(0);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getSku()).isEqualTo("ELEC-001");
        assertThat(dto.getName()).isEqualTo("Laptop Dell");
        assertThat(dto.getCurrentStock()).isEqualTo(8);
        assertThat(dto.getMinStock()).isEqualTo(5);
        assertThat(dto.getUnitPrice()).isEqualByComparingTo("1250.00");
    }

    // ─── getById ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getById con ID existente → retorna el ProductDTO")
    void getById_existingId_returnsProductDTO() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));

        ProductDTO result = productService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getSku()).isEqualTo("ELEC-001");
        verify(productRepository).findById(1L);
    }

    @Test
    @DisplayName("getById con ID inexistente → lanza ProductNotFoundException")
    void getById_nonExistingId_throwsProductNotFoundException() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(999L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("999");
        verify(productRepository).findById(999L);
    }

    // ─── findEntityById ───────────────────────────────────────────────────────

    @Test
    @DisplayName("findEntityById con ID existente → retorna la entidad")
    void findEntityById_existingId_returnsEntity() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));

        Product entity = productService.findEntityById(1L);

        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("findEntityById con ID inexistente → lanza ProductNotFoundException")
    void findEntityById_nonExistingId_throwsException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findEntityById(99L))
                .isInstanceOf(ProductNotFoundException.class);
    }
}
