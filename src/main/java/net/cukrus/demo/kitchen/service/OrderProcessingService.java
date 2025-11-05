package net.cukrus.demo.kitchen.service;

import net.cukrus.demo.kitchen.model.OrderDto;

public interface OrderProcessingService {
    void placeOrder(OrderDto order);
    void pickUpOrder(String orderId);
}
