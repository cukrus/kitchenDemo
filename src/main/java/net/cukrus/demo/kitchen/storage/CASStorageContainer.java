package net.cukrus.demo.kitchen.storage;

import net.cukrus.demo.kitchen.model.OrderDto;
import net.cukrus.demo.kitchen.model.StoredOrder;
import net.cukrus.demo.kitchen.model.Temperature;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/**
 * Concurrent {@link StorageContainer} implementation using Compare-And-Swap to ensure atomicity.
 */
public class CASStorageContainer extends AbstractStorageContainer {
    private final ConcurrentHashMap<String, StoredOrder> orders;
    private final AtomicInteger currentSize;

    public CASStorageContainer(String name, Temperature temp, Integer capacity) {
        super(name, temp, capacity);
        orders = new ConcurrentHashMap<>(capacity);
        currentSize = new AtomicInteger();
    }

    @Override
    public boolean hasSpace() {
        return currentSize.get() < capacity;
    }

    @Override
    public int currentSize() {
        return currentSize.get();
    }

    /**
     * Stores an order if there is space.
     * @param order to store.
     * @return true if stored successfully or item already in this storage, false if capacity reached.
     */
    @Override
    public boolean store(OrderDto order) {
        // Atomicity loop
        for (;;) {
            // Initial capacity check
            int size = currentSize.get();
            if (size >= capacity) {
                return false;
            }
            // CAS check - compare if size changed since initial
            if (currentSize.compareAndSet(size, size + 1)) {
                StoredOrder existing = orders.putIfAbsent(order.id(), new StoredOrder(order, temp == order.temp()));
                if (existing != null) {
                    currentSize.decrementAndGet();
                }
                return true;
            }
        }
    }

    /**
     * Retrieves and removes an order by ID.
     * Returns null if not found.
     */
    @Override
    public StoredOrder retrieve(String orderId) {
        StoredOrder removed = orders.remove(orderId);
        if (removed != null) {
            currentSize.decrementAndGet();
            removed = retrievalFreshnessRecalculation(removed);
        }
        return removed;
    }

    @Override
    public Stream<String> getOrderIdStreamByExpiry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public OrderDto peekById(String orderId) {
        return orders.get(orderId).getOrderDto();
    }
}
