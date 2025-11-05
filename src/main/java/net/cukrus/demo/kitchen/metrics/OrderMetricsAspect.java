package net.cukrus.demo.kitchen.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import net.cukrus.demo.kitchen.config.StorageConfig;
import net.cukrus.demo.kitchen.model.OrderAction;
import net.cukrus.demo.kitchen.model.Temperature;
import net.cukrus.demo.kitchen.service.OrderAuditService;
import net.cukrus.demo.kitchen.storage.StorageContainer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;

@Aspect
@Component
@MetricConfigMarker
public class OrderMetricsAspect {
    private static final Logger LOG = LoggerFactory.getLogger(OrderMetricsAspect.class);

    private final Counter orderPlaceCounter;
    private final Counter orderMoveCounter;
    private final Counter orderPickupCounter;
    private final Counter orderDiscardCounter;
    private final Timer orderPlaceTimer;
    private final Timer orderPickupTimer;
    private final Map<Temperature, Gauge> orderContainerSizeGauges = new EnumMap<>(Temperature.class);
    private final Counter orderAuditTotalCounter;
    private final Counter orderAuditPurgeCounter;
    private final Gauge orderAuditSizeGauge;

    @Autowired
    public OrderMetricsAspect(MeterRegistry registry, StorageConfig storageConfig, OrderAuditService auditService) {
        orderPlaceCounter = Counter.builder("order.place.counter").register(registry);
        orderMoveCounter = Counter.builder("order.move.counter").register(registry);
        orderPickupCounter = Counter.builder("order.pickup.counter").register(registry);
        orderDiscardCounter = Counter.builder("order.discard.counter").register(registry);
        orderPlaceTimer = Timer.builder("order.place.timer").register(registry);
        orderPickupTimer = Timer.builder("order.pickup.timer").register(registry);
        storageConfig.getStorageContainers().forEach(container ->
                orderContainerSizeGauges.put(container.getTemp(),
                        Gauge.builder("order.container.size.gauge", container, StorageContainer::currentSize)
                        .tag("name", container.getName())
                        .tag("temp", container.getTemp().name())
                        .tag("capacity", container.getCapacity().toString())
                        .tag("type", container.getClass().getSimpleName())
                        .register(registry)));
        orderAuditTotalCounter = Counter.builder("order.audit.total.counter").register(registry);
        orderAuditPurgeCounter = Counter.builder("order.audit.purge.counter").register(registry);
        orderAuditSizeGauge = Gauge.builder("order.audit.size.gauge", auditService, OrderAuditService::actionSize)
                        .tag("type", auditService.getClass().getSimpleName())
                        .register(registry);
    }

    @Pointcut("execution(* *..service.StorageManager.placeOrder(..))")
    public void storageManagerPlaceOrderMethod() {}
    @Pointcut("execution(* *..service.StorageManager.pickupOrder(..))")
    public void storageManagerPickupOrderMethod() {}
    @Pointcut("execution(* *..service.OrderAuditService.logAction(..)) && args(orderAction,..)")
    public void storageAuditLogActionMethod(OrderAction orderAction) {}
    @Pointcut("execution(* *..service.OrderAuditService.clearLog(..))")
    public void storageAuditClearLogMethod() {}

    @Around("storageManagerPlaceOrderMethod()")
    public Object placeOrderAroundAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
        LOG.debug("placeOrderAroundAdvice executed");
        long start = System.nanoTime();
        Object result = joinPoint.proceed();
        Duration took = Duration.ofNanos(System.nanoTime() - start);
        orderPlaceTimer.record(took);
        return result;
    }

    @Around("storageManagerPickupOrderMethod()")
    public Object pickupOrderAroundAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
        LOG.debug("pickupOrderAroundAdvice executed");
        long start = System.nanoTime();
        Object result = joinPoint.proceed();
        Duration took = Duration.ofNanos(System.nanoTime() - start);
        orderPickupTimer.record(took);
        return result;
    }

    @After("storageAuditLogActionMethod(orderAction)")
    public void logActionAfterAdvice(OrderAction orderAction) {
        LOG.debug("logActionAfterAdvice executed");
        orderAuditTotalCounter.increment();
        switch (orderAction.action()) {
            case PLACE -> orderPlaceCounter.increment();
            case MOVE -> orderMoveCounter.increment();
            case PICKUP -> orderPickupCounter.increment();
            case DISCARD -> orderDiscardCounter.increment();
        }
    }

    @After("storageAuditClearLogMethod()")
    public void clearLogAfterAdvice() {
        LOG.debug("clearLogAfterAdvice executed");
        orderAuditPurgeCounter.increment();
    }
}
