package model;

public enum OrderStatus {
    PENDING,
    PAYMENT_PROCESSING,
    PAYMENT_SUCCESS,
    PAYMENT_FAILED,
    INVENTORY_UPDATED,
    COMPLETED,
    FAILED
}