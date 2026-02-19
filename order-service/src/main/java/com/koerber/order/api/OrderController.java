package com.koerber.order.api;

import com.koerber.order.api.dto.PlaceOrderRequest;
import com.koerber.order.api.dto.PlacedOrderResponse;
import com.koerber.order.service.OrderPlacementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
public class OrderController {

  private final OrderPlacementService service;

  public OrderController(OrderPlacementService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<PlacedOrderResponse> placeOrder(@RequestBody PlaceOrderRequest request) {
    return ResponseEntity.ok(service.placeOrder(request));
  }
}
