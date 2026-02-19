package com.koerber.order.service;

import com.koerber.order.api.dto.PlaceOrderRequest;
import com.koerber.order.api.dto.PlacedOrderResponse;
import com.koerber.order.domain.OrderEntity;
import com.koerber.order.inventory.InventoryClient;
import com.koerber.order.inventory.dto.InventoryBatchDto;
import com.koerber.order.inventory.dto.InventoryResponse;
import com.koerber.order.inventory.dto.InventoryUpdateRequest;
import com.koerber.order.repo.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderPlacementService {

  private final InventoryClient inventoryClient;
  private final OrderRepository orderRepository;

  public OrderPlacementService(InventoryClient inventoryClient, OrderRepository orderRepository) {
    this.inventoryClient = inventoryClient;
    this.orderRepository = orderRepository;
  }

  @Transactional
  public PlacedOrderResponse placeOrder(PlaceOrderRequest request) {
    if (request.productId() == null || request.quantity() == null || request.quantity() <= 0) {
      throw new IllegalArgumentException("productId and positive quantity are required");
    }

    InventoryResponse inventory = inventoryClient.getInventory(request.productId());
    if (inventory == null || inventory.batches() == null || inventory.batches().isEmpty()) {
      throw new InsufficientInventoryException("No inventory found for product " + request.productId());
    }

    int remaining = request.quantity();
    List<InventoryUpdateRequest.BatchReservation> reservations = new ArrayList<>();
    List<Long> reservedBatchIds = new ArrayList<>();

    for (InventoryBatchDto b : inventory.batches()) { // already sorted by expiry in inventory service
      if (remaining <= 0) break;
      int available = b.quantity() == null ? 0 : b.quantity();
      if (available <= 0) continue;

      int take = Math.min(available, remaining);
      reservations.add(new InventoryUpdateRequest.BatchReservation(b.batchId(), take));
      reservedBatchIds.add(b.batchId());
      remaining -= take;
    }

    if (remaining > 0) {
      throw new InsufficientInventoryException("Insufficient inventory for product " + request.productId()
          + ". Needed " + request.quantity() + ", available " + (request.quantity() - remaining));
    }

    inventoryClient.updateInventory(new InventoryUpdateRequest(request.productId(), reservations));

    OrderEntity entity = new OrderEntity();
    entity.setOrderId(nextOrderId());
    entity.setProductId(request.productId());
    entity.setProductName(inventory.productName() == null ? "UNKNOWN" : inventory.productName());
    entity.setQuantity(request.quantity());
    entity.setStatus("PLACED");
    entity.setOrderDate(LocalDate.now());
    orderRepository.save(entity);

    return new PlacedOrderResponse(
        entity.getOrderId(),
        entity.getProductId(),
        entity.getProductName(),
        entity.getQuantity(),
        entity.getStatus(),
        reservedBatchIds,
        "Order placed. Inventory reserved."
    );
  }

  private Long nextOrderId() {
    // pragmatic ID generation for challenge (H2 in-memory).
    // Start after existing sample CSV IDs (1..10).
    long max = orderRepository.findAll().stream().mapToLong(OrderEntity::getOrderId).max().orElse(10L);
    return max + 1;
  }
}
