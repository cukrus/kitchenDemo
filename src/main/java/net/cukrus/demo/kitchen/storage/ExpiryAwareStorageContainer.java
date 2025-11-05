package net.cukrus.demo.kitchen.storage;

import net.cukrus.demo.kitchen.model.OrderDto;
import net.cukrus.demo.kitchen.model.StoredOrder;
import net.cukrus.demo.kitchen.model.Temperature;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/**
 * Concurrent {@link StorageContainer} implementation using Compare-And-Swap to ensure atomicity.
 * That keeps track of order expiry by sorting by expiry on order storing.
 */
public class ExpiryAwareStorageContainer extends AbstractStorageContainer {
    private final ConcurrentHashMap<String, StoredOrder> orders;
    private final ConcurrentSkipListMap<Long, Set<String>> expirySortedMap;
    private final AtomicInteger currentSize;

    public ExpiryAwareStorageContainer(String name, Temperature temp, Integer capacity) {
        super(name, temp, capacity);
        this.orders = new ConcurrentHashMap<>(capacity);
        this.expirySortedMap = new ConcurrentSkipListMap<>();
        this.currentSize = new AtomicInteger();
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
                StoredOrder toStored = new StoredOrder(order, temp == order.temp());
                StoredOrder existing = orders.putIfAbsent(order.id(), toStored);
                if (existing != null) {
                    currentSize.decrementAndGet();
                } else {
                    expirySortedMap.compute(
                            toStored.getExpiresAt(), (key, val) -> {
                                if (val == null) {
                                    val = ConcurrentHashMap.newKeySet();
                                }
                                val.add(order.id());
                                return val;
                            });
                }
                return true;
            }
        }
    }

    @Override
    public StoredOrder retrieve(String orderId) {
        StoredOrder removed = orders.remove(orderId);
        if (removed != null) {
            currentSize.decrementAndGet();
            expirySortedMap.computeIfPresent(removed.getExpiresAt(), (key, val) -> {
                val.remove(orderId);
                return val.isEmpty() ? null : val;
            });
            Optional.ofNullable(expirySortedMap.get(removed.getExpiresAt())).ifPresent(val -> val.remove(orderId));
            removed = retrievalFreshnessRecalculation(removed);
        }
        return removed;
    }

    @Override
    public Stream<String> getOrderIdStreamByExpiry() {
        return expirySortedMap.entrySet().stream().flatMap(entry -> entry.getValue().stream());
    }

    @Override
    public OrderDto peekById(String orderId) {
        return orders.get(orderId).getOrderDto();
    }
}
