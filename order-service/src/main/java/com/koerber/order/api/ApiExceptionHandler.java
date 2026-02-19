package com.koerber.order.api;

import com.koerber.order.service.InsufficientInventoryException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
        "timestamp", Instant.now().toString(),
        "error", "BAD_REQUEST",
        "message", ex.getMessage()
    ));
  }

  @ExceptionHandler(InsufficientInventoryException.class)
  public ResponseEntity<Map<String, Object>> handleConflict(InsufficientInventoryException ex) {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
        "timestamp", Instant.now().toString(),
        "error", "CONFLICT",
        "message", ex.getMessage()
    ));
  }
}
