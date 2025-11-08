package com.ashutosh.service;

import model.Order;
import model.OrderStatus;

public class OrderProcessor implements Runnable {
    private String processorId;
    private OrderQueue orderQueue;
    private PaymentService paymentService;
    private InventoryService inventoryService;
    private volatile boolean running = true;
    
    public OrderProcessor(String processorId, OrderQueue orderQueue, 
                         PaymentService paymentService, InventoryService inventoryService) {
        this.processorId = processorId;
        this.orderQueue = orderQueue;
        this.paymentService = paymentService;
        this.inventoryService = inventoryService;
    }
    
    @Override
    public void run() {
        System.out.println("🔧 Worker " + processorId + " started");
        
        while (running) {
            Order order = orderQueue.pollOrder();
            
            if (order != null) {
                processOrder(order);
            } else {
                // No orders available, sleep briefly
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        System.out.println("🔧 Worker " + processorId + " stopped");
    }
    
    private void processOrder(Order order) {
        System.out.println("\n[" + processorId + "] Processing: " + order.getOrderId());
        
        // Step 1: Process payment
        boolean paymentSuccess = paymentService.processPayment(order);
        
        if (!paymentSuccess) {
            order.setStatus(OrderStatus.FAILED);
            System.out.println("[" + processorId + "] Order FAILED: " + order.getOrderId());
            return;
        }
        
        // Step 2: Update inventory
        boolean inventorySuccess = inventoryService.updateInventory(order);
        
        if (!inventorySuccess) {
            order.setStatus(OrderStatus.FAILED);
            System.out.println("[" + processorId + "] Order FAILED (Inventory): " + order.getOrderId());
            return;
        }
        
        // Step 3: Mark as completed
        order.setStatus(OrderStatus.COMPLETED);
        System.out.println("[" + processorId + "] ✅ Order COMPLETED: " + order.getOrderId());
    }
    
    public void stop() {
        running = false;
    }
}
