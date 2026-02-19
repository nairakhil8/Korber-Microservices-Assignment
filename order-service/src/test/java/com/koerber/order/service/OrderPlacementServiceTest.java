package com.koerber.order.service;

import com.koerber.order.api.dto.PlaceOrderRequest;
import com.koerber.order.inventory.InventoryClient;
import com.koerber.order.inventory.dto.InventoryBatchDto;
import com.koerber.order.inventory.dto.InventoryResponse;
import com.koerber.order.inventory.dto.InventoryUpdateRequest;
import com.koerber.order.inventory.dto.InventoryUpdateResponse;
import com.koerber.order.repo.OrderRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class OrderPlacementServiceTest {

  @Test
  void reservesFromEarliestExpiryFirst() {
    InventoryClient client = mock(InventoryClient.class);
    OrderRepository repo = mock(OrderRepository.class);

    when(repo.findAll()).thenReturn(java.util.List.of()); // so nextOrderId = 11
    when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

    InventoryResponse inv = new InventoryResponse(
        1002L,
        "Smartphone",
        List.of(
            new InventoryBatchDto(9L, 2, LocalDate.parse("2026-05-31")),
            new InventoryBatchDto(10L, 83, LocalDate.parse("2026-11-15"))
        )
    );

    when(client.getInventory(1002L)).thenReturn(inv);
    when(client.updateInventory(any(InventoryUpdateRequest.class))).thenReturn(new InventoryUpdateResponse(1002L, "ok", List.of(9L, 10L)));

    OrderPlacementService svc = new OrderPlacementService(client, repo);

    var resp = svc.placeOrder(new PlaceOrderRequest(1002L, 3));

    assertThat(resp.reservedFromBatchIds()).containsExactly(9L, 10L);
    verify(client).updateInventory(argThat(req ->
        req.productId().equals(1002L) &&
        req.reservations().size() == 2 &&
        req.reservations().get(0).batchId().equals(9L) &&
        req.reservations().get(0).quantity().equals(2) &&
        req.reservations().get(1).batchId().equals(10L) &&
        req.reservations().get(1).quantity().equals(1)
    ));
  }

  @Test
  void throwsConflictWhenInsufficient() {
    InventoryClient client = mock(InventoryClient.class);
    OrderRepository repo = mock(OrderRepository.class);

    InventoryResponse inv = new InventoryResponse(
        1004L,
        "Headphones",
        List.of(new InventoryBatchDto(3L, 1, LocalDate.parse("2026-08-12")))
    );
    when(client.getInventory(1004L)).thenReturn(inv);

    OrderPlacementService svc = new OrderPlacementService(client, repo);

    assertThatThrownBy(() -> svc.placeOrder(new PlaceOrderRequest(1004L, 5)))
        .isInstanceOf(InsufficientInventoryException.class);
    verify(client, never()).updateInventory(any());
    verify(repo, never()).save(any());
  }
}
