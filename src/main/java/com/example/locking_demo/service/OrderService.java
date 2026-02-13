package com.example.locking_demo.service;

import com.example.locking_demo.entity.Product;
import com.example.locking_demo.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderStatsService statsService;

    // --- PESSIMISTIC LOCKING STRATEGY ---
    @Transactional
    public void placeOrderPessimistic(Long productId, int quantity) {
        // 1. Fetch with PESSIMISTIC_WRITE lock
        // This blocks until the lock is acquired
        Product product = productRepository.findByIdWithPessimisticLock(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // 2. Check stock
        if (product.getStock() < quantity) {
            statsService.incrementOutOfStock();
            throw new IllegalArgumentException("Not enough stock available");
        }

        // 3. Update stock
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
        
        // 4. Update stats
        statsService.incrementPessimisticSuccess();
    }

    // --- OPTIMISTIC LOCKING STRATEGY ---
    @Transactional
    public void placeOrderOptimistic(Long productId, int quantity) {
        try {
            // 1. Fetch normally (no lock)
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            // 2. Check stock
            if (product.getStock() < quantity) {
                statsService.incrementOutOfStock();
                throw new IllegalArgumentException("Not enough stock available");
            }

            // --- SIMULATE PROCESSING DELAY (Added for testing) ---
            // This forces the transaction to stay open longer, ensuring conflicts happen
            try { 
                Thread.sleep(50); 
            } catch (InterruptedException e) { 
                Thread.currentThread().interrupt(); 
            }
            // ----------------------------------------------------

            // 3. Update stock
            product.setStock(product.getStock() - quantity);
            
            // 4. Save (Version check happens here or at transaction commit)
            productRepository.saveAndFlush(product);

            // 5. Update stats
            statsService.incrementOptimisticSuccess();

        } catch (OptimisticLockingFailureException e) {
            // 6. Handle conflict
            statsService.incrementConflict();
            throw e; // Rethrow so the controller can return 409
        }
    }

    // --- RESET FOR TESTING ---
    @Transactional
    public void resetProductState() {
        Product product = productRepository.findById(1L).orElse(new Product(1L, "High-Performance Laptop", 20, 0L));
        product.setStock(20);
        product.setVersion(0L); // Reset version
        productRepository.save(product);
        statsService.reset();
    }
}