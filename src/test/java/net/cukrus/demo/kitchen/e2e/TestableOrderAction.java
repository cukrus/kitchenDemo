package net.cukrus.demo.kitchen.e2e;

import net.cukrus.demo.kitchen.model.KitchenAction;
import net.cukrus.demo.kitchen.model.OrderAction;
import net.cukrus.demo.kitchen.model.StorageTarget;

public record TestableOrderAction(String id, KitchenAction action, StorageTarget target) {
    public static TestableOrderAction fromOrderAction(OrderAction orderAction) {
        return new TestableOrderAction(orderAction.id(), orderAction.action(), orderAction.target());
    }
}
