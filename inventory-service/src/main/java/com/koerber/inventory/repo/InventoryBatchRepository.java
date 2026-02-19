package com.koerber.inventory.repo;

import com.koerber.inventory.domain.InventoryBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, Long> {
  List<InventoryBatch> findByProductIdOrderByExpiryDateAsc(Long productId);
}
