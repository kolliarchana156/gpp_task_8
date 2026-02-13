package com.example.locking_demo.controller;

import com.example.locking_demo.entity.Product;
import com.example.locking_demo.repository.ProductRepository;
import com.example.locking_demo.service.OrderService;
import com.example.locking_demo.service.OrderStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderStatsService statsService;
    private final ProductRepository productRepository;

    // 1. Pessimistic Locking Endpoint
    @PostMapping("/orders/pessimistic")
    public ResponseEntity<Map<String, Object>> createOrderPessimistic(@RequestBody Map<String, Object> payload) {
        Long productId = Long.valueOf(payload.get("productId").toString());
        int quantity = Integer.parseInt(payload.get("quantity").toString());

        orderService.placeOrderPessimistic(productId, quantity);

        Product updatedProduct = productRepository.findById(productId).orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "orderId", "pessimistic-" + System.currentTimeMillis(),
                "productId", productId,
                "quantity", quantity,
                "remainingStock", updatedProduct.getStock()
        ));
    }

    // 2. Optimistic Locking Endpoint
    @PostMapping("/orders/optimistic")
    public ResponseEntity<Map<String, Object>> createOrderOptimistic(@RequestBody Map<String, Object> payload) {
        Long productId = Long.valueOf(payload.get("productId").toString());
        int quantity = Integer.parseInt(payload.get("quantity").toString());

        orderService.placeOrderOptimistic(productId, quantity);

        Product updatedProduct = productRepository.findById(productId).orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "orderId", "optimistic-" + System.currentTimeMillis(),
                "productId", productId,
                "quantity", quantity,
                "remainingStock", updatedProduct.getStock()
        ));
    }

    // 3. Get Product State
    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 4. Reset State
    @PostMapping("/products/reset")
    public ResponseEntity<Map<String, String>> resetState() {
        orderService.resetProductState();
        return ResponseEntity.ok(Map.of("status", "success", "message", "System has been reset."));
    }

    // 5. Get Statistics
    @GetMapping("/orders/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(statsService.getStats());
    }
}