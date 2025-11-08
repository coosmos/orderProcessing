package com.ashutosh.service;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

import model.Order;

// OrderQueue.java
public class OrderQueue {
    private Queue<Order> queue;
    private AtomicInteger orderCount;
    
    public OrderQueue() {
        this.queue = new ConcurrentLinkedQueue<>();
        this.orderCount = new AtomicInteger(0);
    }
    
    public void addOrder(Order order) {
        queue.offer(order);
        orderCount.incrementAndGet();
        System.out.println("✓ Order added to queue: " + order.getOrderId());
    }
    
    public Order pollOrder() {
        return queue.poll();
    }
    
    public int getQueueSize() {
        return queue.size();
    }
    
    public int getTotalProcessed() {
        return orderCount.get() - queue.size();
    }
}