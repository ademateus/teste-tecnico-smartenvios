package br.com.poc.trackingmock.controller;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/client/Carriers/Tracking/")
public class TrackingMockController {
    @GetMapping("/{trackingCode}")
    public Map get(@PathVariable("trackingCode") String trackingCode) {
        return Map.of("trackingCode", trackingCode, "carrier", "Carriers", "events", List.of(Map.of("timestamp", "2025-01-20T10:30:00Z", "status", "Em trânsito", "location", "São Paulo, SP")));
    }
}