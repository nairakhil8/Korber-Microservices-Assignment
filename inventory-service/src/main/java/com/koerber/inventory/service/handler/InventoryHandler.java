package com.koerber.inventory.service.handler;

import com.koerber.inventory.api.dto.InventoryResponse;
import com.koerber.inventory.api.dto.InventoryUpdateRequest;
import com.koerber.inventory.api.dto.InventoryUpdateResponse;

public interface InventoryHandler {
  InventoryResponse getBatchesSortedByExpiry(Long productId);
  InventoryUpdateResponse applyReservation(InventoryUpdateRequest request);
}
