package model;

public class Order {
    private String orderId;
    private String customerId;
    private Product product;
    private int quantity;
    private OrderStatus status;
    private long timestamp;
    
    public Order(String orderId, String customerId, Product product, int quantity) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.product = product;
        this.quantity = quantity;
        this.status = OrderStatus.PENDING;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters
    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public OrderStatus getStatus() { return status; }
    public double getTotalAmount() { return product.getPrice() * quantity; }
    
    // Setter
    public void setStatus(OrderStatus status) { 
        this.status = status; 
    }
    
    @Override
    public String toString() {
        return String.format("Order[%s] - Customer: %s, Product: %s, Qty: %d, Status: %s",
            orderId, customerId, product.getName(), quantity, status);
    }
}