package com.koerber.inventory.service.handler;

import org.springframework.stereotype.Component;

/**
 * Factory to choose inventory handling logic.
 * Today it returns DefaultInventoryHandler, but new handlers can be added without
 * changing controllers (e.g., per product type, warehouse, reservation strategies).
 */
@Component
public class InventoryHandlerFactory {

  private final DefaultInventoryHandler defaultHandler;

  public InventoryHandlerFactory(DefaultInventoryHandler defaultHandler) {
    this.defaultHandler = defaultHandler;
  }

  public InventoryHandler getHandler(Long productId) {
    // Extension point: choose handler based on product, warehouse, policy, etc.
    return defaultHandler;
  }
}
