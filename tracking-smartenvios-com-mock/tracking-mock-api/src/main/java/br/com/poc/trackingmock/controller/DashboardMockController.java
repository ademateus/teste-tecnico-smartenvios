package br.com.poc.trackingmock.controller;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/dashboard/tracking")
public class DashboardMockController {
    @PostMapping("/update")
    public Map update(@RequestBody Map req) {
        return Map.of("success", true, "message", "Dashboard atualizado com sucesso");
    }
}