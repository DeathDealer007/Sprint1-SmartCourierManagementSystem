package com.capg.smartcourier.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.capg.smartcourier.entity.Delivery;
import com.capg.smartcourier.event.TrackingEvent;
import com.capg.smartcourier.exception.ResourceNotFoundException;
import com.capg.smartcourier.messaging.MessageProducer;
import com.capg.smartcourier.repository.DeliveryRepository;

@Service
public class DeliveryService {

    @Autowired
    private DeliveryRepository repo;

    @Autowired
    private MessageProducer producer;

    // ✅ CREATE DELIVERY + SEND EVENT
    public Delivery createDelivery(Delivery delivery) {

        // 🔗 Set relationships properly
        if (delivery.getParcel() != null) {
            delivery.getParcel().setDelivery(delivery);
        }

        if (delivery.getAddresses() != null) {
            delivery.getAddresses().forEach(addr -> addr.setDelivery(delivery));
        }

        // ✅ Set default status if not provided
        if (delivery.getStatus() == null) {
            delivery.setStatus("CREATED");
        }

        // 💾 Save delivery
        Delivery saved = repo.save(delivery);

        // 📤 Send message (SAFE check)
        if (producer != null) {
            TrackingEvent event = new TrackingEvent(
                    saved.getTrackingNumber(),
                    "CREATED",
                    "Warehouse",
                    "Order created"
            );

            producer.sendTrackingEvent(event);
        }

        return saved;
    }

    // ✅ GET ALL
    public List<Delivery> getAllDeliveries() {

        List<Delivery> list = repo.findAll();

        if (list.isEmpty()) {
            throw new ResourceNotFoundException("No deliveries found");
        }

        return list;
    }

    // ✅ GET BY ID
    public Delivery getDeliveryById(Long id) {

        return repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Delivery not found with id: " + id));
    }

    // ✅ UPDATE DELIVERY
    public Delivery updateDelivery(Long id, String status) {

        Delivery delivery = repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Delivery not found with id: " + id));

        delivery.setStatus(status);

        return repo.save(delivery);
    }
}