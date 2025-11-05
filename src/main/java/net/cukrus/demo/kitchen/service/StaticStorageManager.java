package net.cukrus.demo.kitchen.service;

import net.cukrus.demo.kitchen.config.StorageConfig;
import net.cukrus.demo.kitchen.model.KitchenAction;
import net.cukrus.demo.kitchen.model.OrderAction;
import net.cukrus.demo.kitchen.model.OrderDto;
import net.cukrus.demo.kitchen.storage.StorageContainer;
import net.cukrus.demo.kitchen.model.StorageTarget;
import net.cukrus.demo.kitchen.model.StoredOrder;
import net.cukrus.demo.kitchen.model.Temperature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A {@link StorageManager} implementation that manages static amount of {@link StorageContainer}s.
 * This implementation is able to hold only one {@link StorageContainer} per {@link Temperature} that remain static
 * from the moment of instance creation, meaning it doesn't support any changes at runtime.
 */
@Service
public class StaticStorageManager implements StorageManager {

    private final OrderAuditService auditService;
    private final Map<String, Temperature> ordersByTemp = new ConcurrentHashMap<>();
    private final Map<Temperature, StorageContainer> containersByTemp = new EnumMap<>(Temperature.class);

    @Autowired
    public StaticStorageManager(StorageConfig storageConfig, OrderAuditService auditService) {
        storageConfig.getStorageContainers().forEach(container -> containersByTemp.put(container.getTemp(), container));
        this.auditService = auditService;
    }

    @Override
    public boolean placeOrder(OrderDto order) {
        var action = KitchenAction.PLACE;
        Temperature orderTemp = order.temp();
        //Try to store a cooked order at its ideal temperature
        StorageContainer container = containersByTemp.get(orderTemp);
        if (storeOrderInContainer(container, order, action)) {
            return true;
        }
        //If the ideal option is full and ideal temperature is not room - try place on the shelf.
        if (Temperature.ROOM != orderTemp) {
            container = containersByTemp.get(Temperature.ROOM);
            if (storeOrderInContainer(container, order, action)) {
                return true;
            }
        }
        //If the shelf is also full (or its ideal and only placement option is room temp. and it already failed),
        //system should make room for the new order placement on the shelf (room temp.).
        makeSpaceForOrderOfTemp(orderTemp);
        //store order on the shelf (room temp.).
        return storeOrderInContainer(container, order, action);
    }

    @Override
    public boolean moveOrder(String orderId) {
        //retrieve order from one container and recalculate its freshness
        OrderDto order = containersByTemp.get(Temperature.ROOM).retrieve(orderId).getOrderDto();
        //then store it in another container
        return storeOrderInContainer(containersByTemp.get(order.temp()), order, KitchenAction.MOVE);
    }

    @Override
    public boolean pickupOrder(String orderId) {
        var orderStoredInTemp = ordersByTemp.get(orderId);
        //retrieve order from one container and recalculate its freshness
        StoredOrder order = containersByTemp.get(orderStoredInTemp).retrieve(orderId);
        boolean orderExpired = order.isExpired();
        //if order expired - discard, otherwise - pickup
        removeOrder(order.getOrderDto(), orderExpired ? KitchenAction.DISCARD : KitchenAction.PICKUP, orderStoredInTemp.getTarget());
        return !orderExpired;
    }

    @Override
    public void discardOrder(String orderId) {
        var orderStoredInTemp = ordersByTemp.get(orderId);
        StoredOrder order = containersByTemp.get(orderStoredInTemp).retrieve(orderId);
        removeOrder(order.getOrderDto(), KitchenAction.DISCARD, orderStoredInTemp.getTarget());
    }

    private boolean storeOrderInContainer(StorageContainer container, OrderDto order, KitchenAction action) {
        if (container.store(order)) {
            ordersByTemp.put(order.id(), container.getTemp());
            logAuditAction(order.id(), action, container.getTemp().getTarget());
            return true;
        }
        return false;
    }

    private void logAuditAction(String orderId, KitchenAction action, StorageTarget target) {
        auditService.logAction(new OrderAction(Instant.now(), orderId, action, target));
    }

    /**
     * If the shelf is also full, the system should first move an existing, cold or hot order on the shelf to either the
     * cooler or heater, respectively, if there is room. If no such move is possible, an order stored on the shelf must
     * be selected – thoughtfully using a criteria of your choice – and discarded first to make room for the new order.
     * @param orderTemp order ideal temperature to make room for.
     */
    void makeSpaceForOrderOfTemp(Temperature orderTemp) {
        Set<Temperature> movableTemps = new HashSet<>();
        Temperature oppositeTemp = orderTemp.getOpposite();
        if (oppositeTemp != null) {
            if (containersByTemp.get(oppositeTemp).hasSpace()) {
                movableTemps.add(oppositeTemp);
            }
        } else {
            if (containersByTemp.get(Temperature.COLD).hasSpace()) {
                movableTemps.add(Temperature.COLD);
            }
            if (containersByTemp.get(Temperature.HOT).hasSpace()) {
                movableTemps.add(Temperature.HOT);
            }
        }
        var roomStorage = containersByTemp.get(Temperature.ROOM);
        if (movableTemps.isEmpty()) {
            roomStorage.getOrderIdStreamByExpiry()
                    .findFirst()
                    .ifPresent(this::discardOrder);
        } else {
            roomStorage.getOrderIdStreamByExpiry()
                    .filter(orderId -> movableTemps.contains(roomStorage.peekById(orderId).temp()))
                    .findFirst()
                    .ifPresent(this::moveOrder);
        }
    }

    private void removeOrder(OrderDto dto, KitchenAction action, StorageTarget target) {
        ordersByTemp.remove(dto.id());
        logAuditAction(dto.id(), action, target);
    }
}
