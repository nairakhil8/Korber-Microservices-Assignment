package com.koerber.inventory.service;

import com.koerber.inventory.api.dto.InventoryResponse;
import com.koerber.inventory.api.dto.InventoryUpdateRequest;
import com.koerber.inventory.api.dto.InventoryUpdateResponse;
import com.koerber.inventory.service.handler.InventoryHandler;
import com.koerber.inventory.service.handler.InventoryHandlerFactory;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class InventoryFacadeServiceTest {

  @Test
  void delegatesToHandlerFromFactory() {
    InventoryHandlerFactory factory = mock(InventoryHandlerFactory.class);
    InventoryHandler handler = mock(InventoryHandler.class);

    when(factory.getHandler(1001L)).thenReturn(handler);
    when(handler.getBatchesSortedByExpiry(1001L)).thenReturn(new InventoryResponse(1001L, "Laptop", java.util.List.of()));

    InventoryFacadeService svc = new InventoryFacadeService(factory);

    InventoryResponse resp = svc.getInventory(1001L);

    assertThat(resp.productId()).isEqualTo(1001L);
    verify(factory).getHandler(1001L);
    verify(handler).getBatchesSortedByExpiry(1001L);
  }

  @Test
  void updateDelegates() {
    InventoryHandlerFactory factory = mock(InventoryHandlerFactory.class);
    InventoryHandler handler = mock(InventoryHandler.class);

    InventoryUpdateRequest req = new InventoryUpdateRequest(1002L, java.util.List.of(new InventoryUpdateRequest.BatchReservation(9L, 3)));

    when(factory.getHandler(1002L)).thenReturn(handler);
    when(handler.applyReservation(req)).thenReturn(new InventoryUpdateResponse(1002L, "ok", java.util.List.of(9L)));

    InventoryFacadeService svc = new InventoryFacadeService(factory);

    InventoryUpdateResponse resp = svc.updateInventory(req);

    assertThat(resp.updatedBatchIds()).containsExactly(9L);
    verify(handler).applyReservation(req);
  }
}
