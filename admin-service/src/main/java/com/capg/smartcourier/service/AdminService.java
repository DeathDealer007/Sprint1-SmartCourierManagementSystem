package com.capg.smartcourier.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.capg.smartcourier.feign.DeliveryClient;
import com.capg.smartcourier.feign.TrackingClient;

@Service
public class AdminService {

    @Autowired
    private DeliveryClient deliveryClient;

    @Autowired
    private TrackingClient trackingClient;
    
    public Object updateDelivery(Long id, Map<String, String> body) {
        return deliveryClient.updateDelivery(id, body);
    }

    public List<Object> getAllDeliveries() {
        return deliveryClient.getAllDeliveries();
    }

    public List<Object> getTracking(String trackingNumber) {
        return trackingClient.getTracking(trackingNumber);
    }
    
}