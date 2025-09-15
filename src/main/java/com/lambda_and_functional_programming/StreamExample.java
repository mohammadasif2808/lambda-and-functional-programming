package com.lambda_and_functional_programming;

import com.lambda_and_functional_programming.model.Product;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class StreamExample {
    private List<Product> products = Arrays.asList(
        new Product(1L, "iPhone", 999.99, "Electronics"),
        new Product(2L, "Samsung TV", 799.99, "Electronics"),
        new Product(3L, "Running Shoes", 89.99, "Sports"),
        new Product(4L, "Coffee Maker", 49.99, "Kitchen"),
        new Product(5L, "Gaming Console", 499.99, "Electronics")
    );

    // Filter example
    public List<Product> getExpensiveElectronics() {
        return products.stream()
            .filter(p -> p.getCategory().equals("Electronics"))
            .filter(p -> p.getPrice() > 500)
            .collect(Collectors.toList());
    }

    // Map example
    public List<String> getProductNames() {
        return products.stream()
            .map(Product::getName)
            .collect(Collectors.toList());
    }

    // Parallel stream example
    public double calculateTotalPriceParallel() {
        return products.parallelStream()
            .mapToDouble(Product::getPrice)
            .sum();
    }

    // Group by example
    public Map<String, List<Product>> groupByCategory() {
        return products.stream()
            .collect(Collectors.groupingBy(Product::getCategory));
    }

    // IntStream example
    public void demonstrateIntStream() {
        // Sum of first 100 numbers
        int sum = IntStream.range(1, 101)
            .sum();
        System.out.println("Sum of first 100 numbers: " + sum);

        // Parallel processing of numbers
        boolean anyMatch = IntStream.range(1, 1000000)
            .parallel()
            .anyMatch(n -> n % 2 == 0 && n % 7 == 0 && n % 11 == 0);
        System.out.println("Found number divisible by 2, 7, and 11: " + anyMatch);
    }
}
