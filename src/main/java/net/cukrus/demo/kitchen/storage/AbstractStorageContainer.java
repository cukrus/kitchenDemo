package net.cukrus.demo.kitchen.storage;

import lombok.Getter;
import net.cukrus.demo.kitchen.model.StoredOrder;
import net.cukrus.demo.kitchen.model.Temperature;
import net.cukrus.demo.kitchen.utils.TimeUtils;

import java.time.Instant;

@Getter
public abstract class AbstractStorageContainer implements StorageContainer {
    protected final String name;
    protected final Temperature temp;
    protected final Integer capacity;

    protected AbstractStorageContainer(String name, Temperature temp, Integer capacity) {
        this.name = name;
        this.temp = temp;
        this.capacity = capacity;
    }

    /**
     * Copies retrieved order with recalculated freshness
     * @param toCopy retrieved order
     * @return copied order with new freshness value
     */
    protected StoredOrder retrievalFreshnessRecalculation(StoredOrder toCopy) {
        long wasStoredFor = Instant.now().toEpochMilli() - toCopy.getStoredAt();
        long newFreshness = toCopy.getOrderDto().freshness() - TimeUtils.millisToSeconds(toCopy.isIdeallyStored() ? wasStoredFor : (wasStoredFor * 2));
        return toCopy.copyWithOrderDto(toCopy.getOrderDto().copyWithFreshness(newFreshness < 0 ? 0 : newFreshness));
    }
}
