package com.machntek.observabilitytest.controller;

import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/api/custom")
public class CustomMetricController {

    private final Counter orderCounter;
    private final List<String> queue = new ArrayList<>();

    public CustomMetricController(MeterRegistry registry) {
        // Counter: increments monotonically
        this.orderCounter = Counter.builder("custom.order.count")
                .description("Number of orders placed")
                .tag("type", "standard")
                .register(registry);

        // Gauge: tracks the size of the queue list
        Gauge.builder("custom.queue.size", queue, List::size)
                .description("Current size of the order queue")
                .register(registry);
    }

    @PostMapping("/order")
    // @Timed(value = "custom.order.timer", description = "Time taken to place an
    // order")
    public String placeOrder() throws InterruptedException {
        // Simulate processing time
        Thread.sleep(new Random().nextInt(500));

        queue.add("Order-" + System.currentTimeMillis());
        orderCounter.increment();

        return "Order placed!";
    }

    @PostMapping("/cancel")
    public String cancelOrder() {
        if (!queue.isEmpty()) {
            queue.remove(0);
        }
        return "Oldest order removed (cancelled)!";
    }

    @GetMapping("/queue")
    public int getQueueSize() {
        return queue.size();
    }
}
