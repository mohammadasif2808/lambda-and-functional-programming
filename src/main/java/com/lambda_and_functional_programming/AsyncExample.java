package com.lambda_and_functional_programming;

import com.lambda_and_functional_programming.model.Product;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;

public class AsyncExample {

    // Simple async operation
    public CompletableFuture<Product> fetchProductAsync(Long id) {
        return CompletableFuture.supplyAsync(() -> {
            // Simulate network delay
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return new Product(id, "Sample Product", 99.99, "Sample Category");
        });
    }

    // Chain of async operations with exception handling
    public CompletableFuture<Double> processProductPriceAsync(Long id) {
        return fetchProductAsync(id)
            .thenApply(product -> {
                // Apply discount
                double discountedPrice = product.getPrice() * 0.9;
                if (discountedPrice < 0) {
                    throw new IllegalStateException("Price cannot be negative");
                }
                return discountedPrice;
            })
            .exceptionally(throwable -> {
                System.err.println("Error processing price: " + throwable.getMessage());
                return 0.0;
            });
    }

    // Combining multiple async operations
    public CompletableFuture<Void> processTwoProductsAsync(Long id1, Long id2) {
        CompletableFuture<Product> future1 = fetchProductAsync(id1);
        CompletableFuture<Product> future2 = fetchProductAsync(id2);

        return CompletableFuture.allOf(future1, future2)
            .thenRun(() -> {
                try {
                    Product p1 = future1.get();
                    Product p2 = future2.get();
                    System.out.println("Total price: " + (p1.getPrice() + p2.getPrice()));
                } catch (InterruptedException | ExecutionException e) {
                    Thread.currentThread().interrupt();
                }
            });
    }

    // Timeout handling example
    public Product fetchProductWithTimeout(Long id) {
        try {
            return fetchProductAsync(id)
                .completeOnTimeout(new Product(0L, "Timeout Product", 0.0, "Timeout"), 2, TimeUnit.SECONDS)
                .get();
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            return new Product(0L, "Error Product", 0.0, "Error");
        }
    }

    // Example of handling race conditions
    public void demonstrateRaceConditionHandling() {
        Object lock = new Object();
        double[] total = {0.0}; // Shared resource

        // Safe way to update shared resource
        CompletableFuture<Void> task1 = CompletableFuture.runAsync(() -> {
            synchronized (lock) {
                total[0] += 100;
            }
        });

        CompletableFuture<Void> task2 = CompletableFuture.runAsync(() -> {
            synchronized (lock) {
                total[0] += 50;
            }
        });

        CompletableFuture.allOf(task1, task2).join();
        System.out.println("Final total after concurrent operations: " + total[0]);
    }

    // Example of task execution and concurrency
    public void demonstrateConcurrencyModel() {
        // Create a pipeline of async operations
        CompletableFuture<String> pipeline = CompletableFuture
            .supplyAsync(() -> "Start ")
            .thenApplyAsync(s -> s + "Processing ")
            .thenApply(s -> s + "Done")
            .thenApply(String::trim);

        // Handle completion
        pipeline.whenComplete((result, throwable) -> {
            if (throwable != null) {
                System.err.println("Error in pipeline: " + throwable.getMessage());
            } else {
                System.out.println("Pipeline result: " + result);
            }
        });

        // Wait for completion
        pipeline.join();
    }
}
