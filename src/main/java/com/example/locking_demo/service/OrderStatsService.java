package com.example.locking_demo.service;

import lombok.Getter;
import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Map;
import java.util.HashMap;

@Service
@Getter
public class OrderStatsService {

    private final AtomicLong successfulOrdersPessimistic = new AtomicLong(0);
    private final AtomicLong successfulOrdersOptimistic = new AtomicLong(0);
    private final AtomicLong failedOrdersOutOfStock = new AtomicLong(0);
    private final AtomicLong failedOrdersConflict = new AtomicLong(0);

    // We are not measuring wait time for this simple demo, so returning -1
    private final long averageLockWaitTimeMs = -1;

    public void incrementPessimisticSuccess() {
        successfulOrdersPessimistic.incrementAndGet();
    }

    public void incrementOptimisticSuccess() {
        successfulOrdersOptimistic.incrementAndGet();
    }

    public void incrementOutOfStock() {
        failedOrdersOutOfStock.incrementAndGet();
    }

    public void incrementConflict() {
        failedOrdersConflict.incrementAndGet();
    }

    public void reset() {
        successfulOrdersPessimistic.set(0);
        successfulOrdersOptimistic.set(0);
        failedOrdersOutOfStock.set(0);
        failedOrdersConflict.set(0);
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("successfulOrdersPessimistic", successfulOrdersPessimistic.get());
        stats.put("successfulOrdersOptimistic", successfulOrdersOptimistic.get());
        stats.put("failedOrdersOutOfStock", failedOrdersOutOfStock.get());
        stats.put("failedOrdersConflict", failedOrdersConflict.get());
        stats.put("averageLockWaitTimeMs", averageLockWaitTimeMs);
        return stats;
    }
}