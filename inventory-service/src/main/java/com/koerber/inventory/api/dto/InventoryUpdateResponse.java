package com.koerber.inventory.api.dto;

import java.util.List;

public record InventoryUpdateResponse(Long productId, String message, List<Long> updatedBatchIds) {}
