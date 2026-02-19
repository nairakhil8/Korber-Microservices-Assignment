package com.koerber.order.inventory.dto;

import java.util.List;

public record InventoryResponse(Long productId, String productName, List<InventoryBatchDto> batches) {}
