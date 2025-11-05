package net.cukrus.demo.kitchen.service;

import net.cukrus.demo.kitchen.model.OrderDto;

/**
 * Interface marking that implementing classes should be able to handle various Order related storing actions.
 */
public interface StorageManager {
    /**
     * a new order is stored per the placement logic after making room, if needed
     */
    boolean placeOrder(OrderDto order);
    /**
     * an order is moved from the shelf to the cooler or heater as appropriate
     */
    boolean moveOrder(String orderId);
    /**
     * an order is picked up
     */
    boolean pickupOrder(String orderId);
    /**
     * an order is discarded
     */
    void discardOrder(String orderId);
}
