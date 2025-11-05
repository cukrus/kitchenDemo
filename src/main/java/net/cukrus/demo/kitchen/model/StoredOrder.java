package net.cukrus.demo.kitchen.model;

import lombok.Getter;
import net.cukrus.demo.kitchen.utils.TimeUtils;

import java.time.Instant;

@Getter
public class StoredOrder implements Comparable<StoredOrder> {
    private final OrderDto orderDto;
    private final boolean ideallyStored;
    private final Long storedAt;
    private final Long expiresAt;

    public StoredOrder(OrderDto orderDto, boolean ideallyStored) {
        this.orderDto = orderDto;
        this.ideallyStored = ideallyStored;
        this.storedAt = Instant.now().toEpochMilli();
        //An order not stored at its ideal temperature degrades twice as quickly
        long freshness = TimeUtils.secondsToMillis(orderDto.freshness());
        this.expiresAt = storedAt + (ideallyStored ? freshness : (freshness / 2));
    }

    @Override
    public int compareTo(StoredOrder o) {
        return expiresAt.compareTo(o.expiresAt);
    }

    public boolean isExpired() {
        return expiresAt.compareTo(Instant.now().toEpochMilli()) <= 0;
    }

    /**
     * @param orderDto new orderDto value
     * @return copy of this StoredOrder with new orderDto
     */
    public StoredOrder copyWithOrderDto(OrderDto orderDto) {
        return new StoredOrder(orderDto, ideallyStored);
    }
}
