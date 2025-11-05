package net.cukrus.demo.kitchen.service;

import net.cukrus.demo.kitchen.model.OrderDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;

/**
 * Default implementation of {@link OrderProcessingService} that uses a cached thread pool {@link ExecutorService}
 * to asynchronously process orders.
 */
@Service
public class DefaultOrderProcessingService implements OrderProcessingService {
    private final StorageManager storageManager;
    private final ExecutorService orderExecutor;

    @Autowired
    public DefaultOrderProcessingService(StorageManager storageManager, ExecutorService orderExecutor) {
        this.storageManager = storageManager;
        this.orderExecutor = orderExecutor;
    }

    @Override
    public void placeOrder(OrderDto order) {
        orderExecutor.execute(() -> storageManager.placeOrder(order));
    }

    @Override
    public void pickUpOrder(String orderId) {
        orderExecutor.execute(() -> storageManager.pickupOrder(orderId));
    }
}
