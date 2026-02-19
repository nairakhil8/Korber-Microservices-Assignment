package com.koerber.inventory.service;

import com.koerber.inventory.api.dto.InventoryResponse;
import com.koerber.inventory.api.dto.InventoryUpdateRequest;
import com.koerber.inventory.api.dto.InventoryUpdateResponse;
import com.koerber.inventory.service.handler.InventoryHandlerFactory;
import org.springframework.stereotype.Service;

@Service
public class InventoryFacadeService {

  private final InventoryHandlerFactory factory;

  public InventoryFacadeService(InventoryHandlerFactory factory) {
    this.factory = factory;
  }

  public InventoryResponse getInventory(Long productId) {
    return factory.getHandler(productId).getBatchesSortedByExpiry(productId);
  }

  public InventoryUpdateResponse updateInventory(InventoryUpdateRequest request) {
    return factory.getHandler(request.productId()).applyReservation(request);
  }
}
