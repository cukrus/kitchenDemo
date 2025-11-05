package net.cukrus.demo.kitchen.storage;

import net.cukrus.demo.kitchen.model.OrderDto;
import net.cukrus.demo.kitchen.model.StoredOrder;
import net.cukrus.demo.kitchen.model.Temperature;

import java.util.stream.Stream;

public interface StorageContainer {
    String getName();
    Temperature getTemp();
    Integer getCapacity();

    boolean hasSpace();

    int currentSize();

    /**
     * Stores an order if there is space.
     * @param order to store.
     * @return true if stored successfully or item already in this storage, false if capacity reached.
     */
    boolean store(OrderDto order);

    /**
     * Retrieves and removes an order by ID.
     * @return StoredOrder removed from storage with recalculated freshness, or null if not found.
     */
    StoredOrder retrieve(String orderId);

    /**
     * @return get Stream of orderIds in expiration order
     */
    Stream<String> getOrderIdStreamByExpiry();

    /**
     * fetch OrderDto by orderId
     */
    OrderDto peekById(String orderId);
}
