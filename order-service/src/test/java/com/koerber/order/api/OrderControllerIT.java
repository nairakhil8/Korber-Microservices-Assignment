package com.koerber.order.api;

import com.koerber.order.inventory.InventoryClient;
import com.koerber.order.inventory.dto.InventoryBatchDto;
import com.koerber.order.inventory.dto.InventoryResponse;
import com.koerber.order.inventory.dto.InventoryUpdateResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.beans.factory.annotation.Autowired;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIT {

  @Autowired MockMvc mvc;

  @MockBean InventoryClient inventoryClient;

  @Test
  void placeOrderOk() throws Exception {
    when(inventoryClient.getInventory(1001L)).thenReturn(new InventoryResponse(
        1001L,
        "Laptop",
        List.of(new InventoryBatchDto(1L, 68, LocalDate.parse("2026-06-25")))
    ));
    when(inventoryClient.updateInventory(any())).thenReturn(new InventoryUpdateResponse(1001L, "ok", List.of(1L)));

    mvc.perform(post("/order")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"productId\":1001,\"quantity\":2}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.productId").value(1001))
        .andExpect(jsonPath("$.status").value("PLACED"))
        .andExpect(jsonPath("$.reservedFromBatchIds[0]").value(1));
  }

  @Test
  void placeOrderConflict() throws Exception {
    when(inventoryClient.getInventory(1001L)).thenReturn(new InventoryResponse(
        1001L,
        "Laptop",
        List.of(new InventoryBatchDto(1L, 1, LocalDate.parse("2026-06-25")))
    ));

    mvc.perform(post("/order")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"productId\":1001,\"quantity\":5}"))
        .andExpect(status().isConflict());
  }
}
