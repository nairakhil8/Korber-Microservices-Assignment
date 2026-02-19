package com.koerber.order.inventory;

import com.koerber.order.inventory.dto.InventoryResponse;
import com.koerber.order.inventory.dto.InventoryUpdateRequest;
import com.koerber.order.inventory.dto.InventoryUpdateResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class InventoryClient {

  private final WebClient webClient;

  public InventoryClient(@Value("${inventory.base-url}") String baseUrl) {
    this.webClient = WebClient.builder()
        .baseUrl(baseUrl)
        .build();
  }

  public InventoryResponse getInventory(Long productId) {
    return webClient.get()
        .uri("/inventory/{productId}", productId)
        .accept(MediaType.APPLICATION_JSON)
        .retrieve()
        .bodyToMono(InventoryResponse.class)
        .block();
  }

  public InventoryUpdateResponse updateInventory(InventoryUpdateRequest request) {
    return webClient.post()
        .uri("/inventory/update")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(request)
        .retrieve()
        .bodyToMono(InventoryUpdateResponse.class)
        .block();
  }
}
