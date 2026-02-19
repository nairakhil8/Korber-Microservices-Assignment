package com.koerber.inventory.api;

import com.koerber.inventory.api.dto.InventoryResponse;
import com.koerber.inventory.api.dto.InventoryUpdateRequest;
import com.koerber.inventory.api.dto.InventoryUpdateResponse;
import com.koerber.inventory.service.InventoryFacadeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

  private final InventoryFacadeService service;

  public InventoryController(InventoryFacadeService service) {
    this.service = service;
  }

  @GetMapping("/{productId}")
  public ResponseEntity<InventoryResponse> getInventory(@PathVariable("productId") Long productId) {
    return ResponseEntity.ok(service.getInventory(productId));
  }

  @PostMapping("/update")
  public ResponseEntity<InventoryUpdateResponse> update(@RequestBody InventoryUpdateRequest request) {
    return ResponseEntity.ok(service.updateInventory(request));
  }
}
