package net.cukrus.demo.kitchen.api;

import jakarta.validation.Valid;
import net.cukrus.demo.kitchen.model.OrderDto;
import net.cukrus.demo.kitchen.service.OrderProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.concurrent.ExecutorService;

@RestController
@RequestMapping("/order")
public class OrderController {
    private static final Logger LOG = LoggerFactory.getLogger(OrderController.class);

    private final ExecutorService sharedCachedExecutor;
    private final OrderProcessingService orderProcessor;

    @Autowired
    public OrderController(ExecutorService sharedCachedExecutor, OrderProcessingService orderProcessor) {
        this.sharedCachedExecutor = sharedCachedExecutor;
        this.orderProcessor = orderProcessor;
    }

    //INFO: better to do PUT here and ensure idempotency, but not doing it to be able to run multiple scaffolding runs.
    @PostMapping("/place")
    public DeferredResult<ResponseEntity<Void>> placeOrder(@Valid @RequestBody OrderDto order) {
        LOG.info("Received POST placeOrder request for orderId: {}", order.id());
        DeferredResult<ResponseEntity<Void>> result = new DeferredResult<>();
        sharedCachedExecutor.execute(() -> {
            orderProcessor.placeOrder(order);
            LOG.debug("Order sent for processing: {}", order);
            result.setResult(ResponseEntity.ok().build());
        });
        return result;
    }

    @DeleteMapping("/pickup/{orderId}")
    public DeferredResult<ResponseEntity<Void>> pickupOrder(@PathVariable String orderId) {
        LOG.info("Received DELETE pickupOrder request for orderId: {}", orderId);
        DeferredResult<ResponseEntity<Void>> result = new DeferredResult<>();
        sharedCachedExecutor.execute(() -> {
            orderProcessor.pickUpOrder(orderId);
            result.setResult(ResponseEntity.ok().build());
        });
        return result;
    }
}
