package net.cukrus.demo.kitchen.service;

import net.cukrus.demo.kitchen.model.OrderAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Service
public class PrintingOrderAudit implements OrderAuditService {
    private static final Logger LOG = LoggerFactory.getLogger(PrintingOrderAudit.class);

    private final Queue<OrderAction> actionLog = new ConcurrentLinkedQueue<>();

    @Override
    public void logAction(OrderAction orderAction) {
        actionLog.add(orderAction);
        LOG.info("OrderAction logged: {}", orderAction);
    }

    @Override
    public void clearLog() {
        actionLog.clear();
        LOG.info("CLEARED OrderAction log!");
    }

    @Override
    public Collection<OrderAction> getActionLog() {
        return actionLog.stream().toList();
    }

    @Override
    public int actionSize() {
        return actionLog.size();
    }
}
