package com.ashutosh.app;


import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.ashutosh.service.InventoryService;
import com.ashutosh.service.OrderProcessor;
import com.ashutosh.service.OrderQueue;
import com.ashutosh.service.PaymentService;

import model.Order;
import model.Product;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== E-Commerce Order Processing System ===\n");
        
        // Initialize services
        OrderQueue orderQueue = new OrderQueue();
        PaymentService paymentService = new PaymentService();
        InventoryService inventoryService = new InventoryService();
        
        // Initialize products and inventory
        Product laptop = new Product("P001", "Laptop", 999.99);
        Product phone = new Product("P002", "Phone", 699.99);
        Product tablet = new Product("P003", "Tablet", 399.99);
        
        inventoryService.initializeStock("P001", 50);
        inventoryService.initializeStock("P002", 100);
        inventoryService.initializeStock("P003", 75);
        
        System.out.println("📦 Initial Inventory:");
        System.out.println("  Laptop: " + inventoryService.getStock("P001"));
        System.out.println("  Phone: " + inventoryService.getStock("P002"));
        System.out.println("  Tablet: " + inventoryService.getStock("P003"));
        System.out.println();
        
        // Create thread pool with 5 workers
        ExecutorService executor = Executors.newFixedThreadPool(5);
        
        // Start 5 worker threads
        for (int i = 1; i <= 5; i++) {
            OrderProcessor processor = new OrderProcessor(
                "Worker-" + i, 
                orderQueue, 
                paymentService, 
                inventoryService
            );
            executor.submit(processor);
        }
        
        // Simulate incoming orders (producer thread)
        Thread orderGenerator = new Thread(() -> {
            Product[] products = {laptop, phone, tablet};
            
            for (int i = 1; i <= 20; i++) {
                // Random product and quantity
                Product randomProduct = products[(int)(Math.random() * products.length)];
                int quantity = (int)(Math.random() * 3) + 1; // 1-3 items
                
                Order order = new Order(
                    "ORD-" + String.format("%04d", i),
                    "CUST-" + (int)(Math.random() * 100),
                    randomProduct,
                    quantity
                );
                
                orderQueue.addOrder(order);
                
                // Simulate orders coming at different rates
                try {
                    Thread.sleep((long)(Math.random() * 200)); // 0-200ms between orders
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            
            System.out.println("\n✓ All orders generated!\n");
        });
        
        orderGenerator.start();
        
        // Wait for order generation to complete
        try {
            orderGenerator.join();
            
            // Give workers time to process remaining orders
            Thread.sleep(5000);
            
            // Shutdown executor
            executor.shutdown();
            executor.awaitTermination(10, TimeUnit.SECONDS);
            
            // Print summary
            printSummary(paymentService, inventoryService);
            
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }
    
    private static void printSummary(PaymentService paymentService, 
                                     InventoryService inventoryService) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("📊 PROCESSING SUMMARY");
        System.out.println("=".repeat(50));
        
        System.out.println("\n💳 Payment Statistics:");
        System.out.println("  Successful: " + paymentService.getSuccessCount());
        System.out.println("  Failed: " + paymentService.getFailureCount());
        System.out.println("  Total: " + (paymentService.getSuccessCount() + 
                                         paymentService.getFailureCount()));
        
        System.out.println("\n📦 Final Inventory:");
        System.out.println("  Laptop: " + inventoryService.getStock("P001"));
        System.out.println("  Phone: " + inventoryService.getStock("P002"));
        System.out.println("  Tablet: " + inventoryService.getStock("P003"));
        
        System.out.println("\n" + "=".repeat(50));
    }
}