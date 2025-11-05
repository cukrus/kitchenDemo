package net.cukrus.demo.kitchen.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.jvm.ExecutorServiceMetrics;
import net.cukrus.demo.kitchen.metrics.MetricConfigMarker;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ExecutorsConfig {
    @Bean
    @MetricConfigMarker
    public ExecutorService orderExecutor(MeterRegistry registry) {
        ExecutorService executor = Executors.newCachedThreadPool();
        return ExecutorServiceMetrics.monitor(registry, executor, "order_executor", "order");
    }

    @Bean
    @MetricConfigMarker
    public ExecutorService sharedCachedExecutor(MeterRegistry registry) {
        ExecutorService executor = Executors.newCachedThreadPool();
        return ExecutorServiceMetrics.monitor(registry, executor, "shared_executor", "shared");
    }
}
