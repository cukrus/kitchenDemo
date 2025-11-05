package net.cukrus.demo.kitchen.model;

import java.time.Instant;

public record OrderAction(Instant timestamp, String id, KitchenAction action, StorageTarget target) implements Comparable<OrderAction> {
    @Override
    public int compareTo(OrderAction o) {
        return timestamp.compareTo(o.timestamp);
    }
}
