package com.koerber.order.api.dto;

public record PlaceOrderRequest(Long productId, Integer quantity) {}
