package com.stockflow.inventory.controller;

import com.stockflow.inventory.dto.StockAlertDTO;
import com.stockflow.inventory.dto.StockAlertDTO.Severity;
import com.stockflow.inventory.exception.GlobalExceptionHandler;
import com.stockflow.inventory.service.AlertService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlertController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("AlertController — Tests de integración MockMvc")
class AlertControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AlertService alertService;

    // ─── GET /api/v1/alerts ───────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/v1/alerts → 200 OK con alertas CRITICAL y LOW")
    void getAlerts_returnsOkWithAlerts() throws Exception {
        StockAlertDTO critical = StockAlertDTO.builder()
                .productId(1L).productName("Teclado Mecánico").sku("ELEC-003")
                .currentStock(0).minStock(3).severity(Severity.CRITICAL)
                .message("Producto agotado: se requieren al menos 3 unidades")
                .build();

        StockAlertDTO low = StockAlertDTO.builder()
                .productId(2L).productName("Monitor LG").sku("ELEC-002")
                .currentStock(3).minStock(5).severity(Severity.LOW)
                .message("Stock bajo (actual: 3, mínimo: 5)")
                .build();

        when(alertService.getAlerts()).thenReturn(List.of(critical, low));

        mockMvc.perform(get("/api/v1/alerts")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].severity").value("CRITICAL"))
                .andExpect(jsonPath("$[0].currentStock").value(0))
                .andExpect(jsonPath("$[1].productId").value(2))
                .andExpect(jsonPath("$[1].severity").value("LOW"))
                .andExpect(jsonPath("$[1].currentStock").value(3));

        verify(alertService).getAlerts();
    }

    @Test
    @DisplayName("GET /api/v1/alerts sin productos en alerta → 200 OK con lista vacía")
    void getAlerts_noAlerts_returnsEmptyList() throws Exception {
        when(alertService.getAlerts()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/alerts")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("GET /api/v1/alerts con fallback activo → 200 OK con alerta de sistema")
    void getAlerts_withFallback_returnsSystemAlert() throws Exception {
        StockAlertDTO fallback = StockAlertDTO.builder()
                .productId(0L).productName("SISTEMA").sku("N/A")
                .currentStock(0).minStock(0).severity(Severity.CRITICAL)
                .message("Servicio de alertas temporalmente no disponible.")
                .build();

        when(alertService.getAlerts()).thenReturn(List.of(fallback));

        mockMvc.perform(get("/api/v1/alerts")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].productName").value("SISTEMA"))
                .andExpect(jsonPath("$[0].sku").value("N/A"))
                .andExpect(jsonPath("$[0].severity").value("CRITICAL"));
    }

    @Test
    @DisplayName("GET /api/v1/alerts → todos los campos del DTO presentes en la respuesta")
    void getAlerts_responseContainsAllDtoFields() throws Exception {
        StockAlertDTO alert = StockAlertDTO.builder()
                .productId(5L).productName("Router MikroTik").sku("RED-001")
                .currentStock(1).minStock(3).severity(Severity.LOW)
                .message("Stock bajo (actual: 1, mínimo: 3)")
                .build();

        when(alertService.getAlerts()).thenReturn(List.of(alert));

        mockMvc.perform(get("/api/v1/alerts")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(5))
                .andExpect(jsonPath("$[0].productName").value("Router MikroTik"))
                .andExpect(jsonPath("$[0].sku").value("RED-001"))
                .andExpect(jsonPath("$[0].currentStock").value(1))
                .andExpect(jsonPath("$[0].minStock").value(3))
                .andExpect(jsonPath("$[0].severity").value("LOW"))
                .andExpect(jsonPath("$[0].message").exists());
    }
}
