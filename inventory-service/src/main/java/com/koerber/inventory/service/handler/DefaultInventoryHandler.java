package com.koerber.inventory.service.handler;

import com.koerber.inventory.api.dto.InventoryBatchDto;
import com.koerber.inventory.api.dto.InventoryResponse;
import com.koerber.inventory.api.dto.InventoryUpdateRequest;
import com.koerber.inventory.api.dto.InventoryUpdateResponse;
import com.koerber.inventory.domain.InventoryBatch;
import com.koerber.inventory.repo.InventoryBatchRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DefaultInventoryHandler implements InventoryHandler {

  private final InventoryBatchRepository repo;

  public DefaultInventoryHandler(InventoryBatchRepository repo) {
    this.repo = repo;
  }

  @Override
  public InventoryResponse getBatchesSortedByExpiry(Long productId) {
    List<InventoryBatch> batches = repo.findByProductIdOrderByExpiryDateAsc(productId);
    String name = batches.isEmpty() ? null : batches.get(0).getProductName();
    List<InventoryBatchDto> dtos = batches.stream()
        .map(b -> new InventoryBatchDto(b.getBatchId(), b.getQuantity(), b.getExpiryDate()))
        .toList();
    return new InventoryResponse(productId, name, dtos);
  }

  @Override
  @Transactional
  public InventoryUpdateResponse applyReservation(InventoryUpdateRequest request) {
    if (request.reservations() == null || request.reservations().isEmpty()) {
      return new InventoryUpdateResponse(request.productId(), "No reservations to apply.", List.of());
    }

    List<Long> updated = request.reservations().stream().map(InventoryUpdateRequest.BatchReservation::batchId).toList();

    for (InventoryUpdateRequest.BatchReservation r : request.reservations()) {
      InventoryBatch batch = repo.findById(r.batchId())
          .orElseThrow(() -> new IllegalArgumentException("Batch not found: " + r.batchId()));
      if (!batch.getProductId().equals(request.productId())) {
        throw new IllegalArgumentException("Batch " + r.batchId() + " does not belong to product " + request.productId());
      }
      int dec = r.quantity() == null ? 0 : r.quantity();
      if (dec < 0) throw new IllegalArgumentException("Quantity must be >= 0");
      if (batch.getQuantity() < dec) {
        throw new IllegalArgumentException("Insufficient quantity in batch " + r.batchId());
      }
      batch.setQuantity(batch.getQuantity() - dec);
      repo.save(batch);
    }
    return new InventoryUpdateResponse(request.productId(), "Inventory updated.", updated);
  }
}
