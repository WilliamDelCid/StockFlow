package com.stockflow.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockflow.inventory.dto.ProductDTO;
import com.stockflow.inventory.exception.GlobalExceptionHandler;
import com.stockflow.inventory.exception.ProductNotFoundException;
import com.stockflow.inventory.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("ProductController — Tests de integración MockMvc")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    private ProductDTO product1;
    private ProductDTO product2;

    @BeforeEach
    void setUp() {
        product1 = ProductDTO.builder()
                .id(1L).sku("ELEC-001").name("Laptop Dell").category("ELECTRONICA")
                .currentStock(8).minStock(5).unitPrice(new BigDecimal("1250.00"))
                .build();

        product2 = ProductDTO.builder()
                .id(2L).sku("OFIC-001").name("Silla Ergonómica").category("OFICINA")
                .currentStock(2).minStock(3).unitPrice(new BigDecimal("850.00"))
                .build();
    }

    // ─── GET /api/v1/products ─────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/v1/products → 200 OK con lista paginada")
    void getAll_returnsOkWithPagedProducts() throws Exception {
        Page<ProductDTO> page = new PageImpl<>(List.of(product1, product2));
        when(productService.getAll(0, 10, null)).thenReturn(page);

        mockMvc.perform(get("/api/v1/products")
                        .param("page", "0")
                        .param("size", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].sku").value("ELEC-001"))
                .andExpect(jsonPath("$.content[1].sku").value("OFIC-001"));

        verify(productService).getAll(0, 10, null);
    }

    @Test
    @DisplayName("GET /api/v1/products?category=ELECTRONICA → filtra por categoría")
    void getAll_withCategoryFilter_returnsFilteredPage() throws Exception {
        Page<ProductDTO> page = new PageImpl<>(List.of(product1));
        when(productService.getAll(0, 10, "ELECTRONICA")).thenReturn(page);

        mockMvc.perform(get("/api/v1/products")
                        .param("page", "0")
                        .param("size", "10")
                        .param("category", "ELECTRONICA")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].category").value("ELECTRONICA"));
    }

    @Test
    @DisplayName("GET /api/v1/products → usa valores por defecto de paginación")
    void getAll_defaultPagination_usesDefaults() throws Exception {
        Page<ProductDTO> page = new PageImpl<>(List.of(product1));
        when(productService.getAll(anyInt(), anyInt(), isNull())).thenReturn(page);

        mockMvc.perform(get("/api/v1/products")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    // ─── GET /api/v1/products/{id} ────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/v1/products/1 → 200 OK con producto existente")
    void getById_existingProduct_returnsOk() throws Exception {
        when(productService.getById(1L)).thenReturn(product1);

        mockMvc.perform(get("/api/v1/products/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("ELEC-001"))
                .andExpect(jsonPath("$.name").value("Laptop Dell"))
                .andExpect(jsonPath("$.category").value("ELECTRONICA"))
                .andExpect(jsonPath("$.currentStock").value(8))
                .andExpect(jsonPath("$.unitPrice").value(1250.00));

        verify(productService).getById(1L);
    }

    @Test
    @DisplayName("GET /api/v1/products/999 → 404 Not Found con ProductNotFoundException")
    void getById_nonExistingProduct_returns404() throws Exception {
        when(productService.getById(999L)).thenThrow(new ProductNotFoundException(999L));

        mockMvc.perform(get("/api/v1/products/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("999")));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} → 200 OK con todos los campos mapeados")
    void getById_returnsAllFields() throws Exception {
        when(productService.getById(2L)).thenReturn(product2);

        mockMvc.perform(get("/api/v1/products/2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.sku").value("OFIC-001"))
                .andExpect(jsonPath("$.currentStock").value(2))
                .andExpect(jsonPath("$.minStock").value(3));
    }
}
