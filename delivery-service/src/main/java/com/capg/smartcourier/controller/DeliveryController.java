package com.capg.smartcourier.controller;

import com.capg.smartcourier.entity.Delivery;
import com.capg.smartcourier.service.DeliveryService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    @Autowired
    private DeliveryService service;

    // CREATE
    @PostMapping
    public Delivery create(@RequestBody Delivery delivery) {
        return service.createDelivery(delivery);
    }

    // GET ALL
    @GetMapping
    public List<Delivery> getAllDeliveries() {
        return service.getAllDeliveries();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public Delivery getById(@PathVariable Long id) {
        return service.getDeliveryById(id);
    }

    // UPDATE (for admin-service)
    @PutMapping("/{id}")
    public Delivery update(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.updateDelivery(id, body.get("status"));
    }
}