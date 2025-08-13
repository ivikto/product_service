package com.iprody.crm.product_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.metrics.MetricsEndpoint;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/actuator")
public class ActuatorMetricsController {

    private final MetricsEndpoint metricsEndpoint;

    /**
     * Get all metrics
     */
    @GetMapping("/metrics")
    public Map<String, Object> listMetrics() {
        return Map.of("names", metricsEndpoint.listNames().getNames());
    }

    /**
     * Get info about metric by name
     */
    @GetMapping("/metrics/{name}")
    public Object metricDetails(@PathVariable String name) {
        return metricsEndpoint.metric(name, null);
    }
}
