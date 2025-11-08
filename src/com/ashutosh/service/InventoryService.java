package com.ashutosh.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import model.Order;
import model.OrderStatus;

public class InventoryService {
    private ConcurrentHashMap<String, AtomicInteger> inventory;
    
    public InventoryService() {
        inventory = new ConcurrentHashMap<>();
    }
    
    public void initializeStock(String productId, int quantity) {
        inventory.put(productId, new AtomicInteger(quantity));
    }
    
    public boolean updateInventory(Order order) {
        String productId = order.getProduct().getProductId();
        AtomicInteger stock = inventory.get(productId);
        
        if (stock == null) {
            System.out.println("  ⚠️  Product not found: " + productId);
            return false;
        }
        
        // Atomically decrease stock
        int currentStock;
        int newStock;
        do {
            currentStock = stock.get();
            if (currentStock < order.getQuantity()) {
                System.out.println("  ⚠️  Insufficient stock for " + order.getOrderId());
                return false;
            }
            newStock = currentStock - order.getQuantity();
        } while (!stock.compareAndSet(currentStock, newStock));
        
        order.setStatus(OrderStatus.INVENTORY_UPDATED);
        System.out.println("  📦 Inventory updated for " + order.getOrderId() + 
                         " - Remaining: " + newStock);
        return true;
    }
    
    public int getStock(String productId) {
        AtomicInteger stock = inventory.get(productId);
        return stock != null ? stock.get() : 0;
    }
}
