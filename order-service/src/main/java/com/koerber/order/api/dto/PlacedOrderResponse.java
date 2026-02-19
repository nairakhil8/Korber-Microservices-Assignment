package com.koerber.order.api.dto;

import java.util.List;

public record PlacedOrderResponse(
    Long orderId,
    Long productId,
    String productName,
    Integer quantity,
    String status,
    List<Long> reservedFromBatchIds,
    String message
) {}
