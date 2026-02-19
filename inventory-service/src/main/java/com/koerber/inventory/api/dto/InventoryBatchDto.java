package com.koerber.inventory.api.dto;

import java.time.LocalDate;

public record InventoryBatchDto(Long batchId, Integer quantity, LocalDate expiryDate) {}
