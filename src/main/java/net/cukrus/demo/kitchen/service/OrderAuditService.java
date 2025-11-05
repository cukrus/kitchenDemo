package net.cukrus.demo.kitchen.service;

import net.cukrus.demo.kitchen.model.OrderAction;

import java.util.Collection;

public interface OrderAuditService {
    void logAction(OrderAction orderAction);
    void clearLog();
    Collection<OrderAction> getActionLog();
    int actionSize();
}
