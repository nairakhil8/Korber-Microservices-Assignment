package com.koerber.inventory.api.dto;

import java.util.List;

public record InventoryUpdateRequest(Long productId, List<BatchReservation> reservations) {
  public record BatchReservation(Long batchId, Integer quantity) {}
}
