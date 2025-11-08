package com.ashutosh.service;

import java.util.concurrent.atomic.AtomicInteger;

import model.Order;
import model.OrderStatus;

 public class PaymentService {
    private AtomicInteger successCount = new AtomicInteger(0);
    private AtomicInteger failureCount = new AtomicInteger(0);
    
    public boolean processPayment(Order order) {
        try {
            order.setStatus(OrderStatus.PAYMENT_PROCESSING);
            
            // Simulate payment processing time
            Thread.sleep(100);
            
            // 90% success rate simulation
            boolean success = Math.random() > 0.1;
            
            if (success) {
                order.setStatus(OrderStatus.PAYMENT_SUCCESS);
                successCount.incrementAndGet();
                System.out.println("  💳 Payment SUCCESS for " + order.getOrderId() + 
                                 " - Amount: $" + order.getTotalAmount());
                return true;
            } else {
                order.setStatus(OrderStatus.PAYMENT_FAILED);
                failureCount.incrementAndGet();
                System.out.println("  ❌ Payment FAILED for " + order.getOrderId());
                return false;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
    
    public int getSuccessCount() { return successCount.get(); }
    public int getFailureCount() { return failureCount.get(); }
}
