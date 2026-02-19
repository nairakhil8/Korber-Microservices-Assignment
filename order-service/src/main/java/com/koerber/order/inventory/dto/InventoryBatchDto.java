package com.koerber.order.inventory.dto;

import java.time.LocalDate;

public record InventoryBatchDto(Long batchId, Integer quantity, LocalDate expiryDate) {}
