package com.stockflow.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockflow.inventory.dto.MovementRequestDTO;
import com.stockflow.inventory.exception.GlobalExceptionHandler;
import com.stockflow.inventory.exception.InsufficientStockException;
import com.stockflow.inventory.exception.ProductNotFoundException;
import com.stockflow.inventory.model.Movement;
import com.stockflow.inventory.model.Movement.MovementType;
import com.stockflow.inventory.service.MovementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovementController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("MovementController — Tests de integración MockMvc")
class MovementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovementService movementService;

    private Movement savedMovement;

    @BeforeEach
    void setUp() {
        savedMovement = Movement.builder()
                .id(1L).productId(1L).type(MovementType.OUT)
                .quantity(3).reason("Venta al cliente").timestamp(LocalDateTime.now())
                .build();
    }

    // ─── POST /api/v1/movements ───────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/v1/movements con datos válidos → 201 Created")
    void registerMovement_validRequest_returns201() throws Exception {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(1L).type(MovementType.OUT).quantity(3).reason("Venta al cliente")
                .build();

        when(movementService.registerMovement(any(MovementRequestDTO.class))).thenReturn(savedMovement);

        mockMvc.perform(post("/api/v1/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.type").value("OUT"))
                .andExpect(jsonPath("$.quantity").value(3));

        verify(movementService).registerMovement(any(MovementRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/movements tipo IN → 201 Created")
    void registerMovement_typeIN_returns201() throws Exception {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(2L).type(MovementType.IN).quantity(10).reason("Compra de proveedor")
                .build();
        Movement inMovement = Movement.builder()
                .id(2L).productId(2L).type(MovementType.IN)
                .quantity(10).reason("Compra de proveedor").timestamp(LocalDateTime.now())
                .build();

        when(movementService.registerMovement(any(MovementRequestDTO.class))).thenReturn(inMovement);

        mockMvc.perform(post("/api/v1/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("IN"))
                .andExpect(jsonPath("$.quantity").value(10));
    }

    @Test
    @DisplayName("POST /api/v1/movements con stock insuficiente → 422 Unprocessable Entity")
    void registerMovement_insufficientStock_returns422() throws Exception {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(1L).type(MovementType.OUT).quantity(999).reason("Venta masiva")
                .build();

        when(movementService.registerMovement(any(MovementRequestDTO.class)))
                .thenThrow(new InsufficientStockException(1L, 999, 10));

        mockMvc.perform(post("/api/v1/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("999")));
    }

    @Test
    @DisplayName("POST /api/v1/movements con productId nulo → 400 Bad Request")
    void registerMovement_nullProductId_returns400() throws Exception {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(null).type(MovementType.IN).quantity(5).reason("Prueba")
                .build();

        mockMvc.perform(post("/api/v1/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(movementService, never()).registerMovement(any());
    }

    @Test
    @DisplayName("POST /api/v1/movements con quantity=0 → 400 Bad Request")
    void registerMovement_zeroQuantity_returns400() throws Exception {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(1L).type(MovementType.IN).quantity(0).reason("Prueba")
                .build();

        mockMvc.perform(post("/api/v1/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(movementService, never()).registerMovement(any());
    }

    @Test
    @DisplayName("POST /api/v1/movements con reason vacío → 400 Bad Request")
    void registerMovement_blankReason_returns400() throws Exception {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(1L).type(MovementType.IN).quantity(5).reason("")
                .build();

        mockMvc.perform(post("/api/v1/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/movements con producto inexistente → 404 Not Found")
    void registerMovement_productNotFound_returns404() throws Exception {
        MovementRequestDTO request = MovementRequestDTO.builder()
                .productId(888L).type(MovementType.IN).quantity(5).reason("Compra")
                .build();

        when(movementService.registerMovement(any(MovementRequestDTO.class)))
                .thenThrow(new ProductNotFoundException(888L));

        mockMvc.perform(post("/api/v1/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ─── GET /api/v1/movements/{productId}/history ────────────────────────────

    @Test
    @DisplayName("GET /api/v1/movements/{productId}/history → 200 OK con historial")
    void getMovementHistory_existingProduct_returnsHistory() throws Exception {
        Movement m1 = Movement.builder().id(1L).productId(1L).type(MovementType.IN)
                .quantity(5).reason("Compra").timestamp(LocalDateTime.now().minusDays(1)).build();
        Movement m2 = Movement.builder().id(2L).productId(1L).type(MovementType.OUT)
                .quantity(2).reason("Venta").timestamp(LocalDateTime.now()).build();

        when(movementService.getMovementHistory(1L)).thenReturn(List.of(m2, m1));

        mockMvc.perform(get("/api/v1/movements/1/history")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("OUT"))
                .andExpect(jsonPath("$[1].type").value("IN"));
    }
}
