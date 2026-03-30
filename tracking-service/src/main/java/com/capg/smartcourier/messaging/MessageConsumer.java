package com.capg.smartcourier.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.capg.smartcourier.entity.Tracking;
import com.capg.smartcourier.event.TrackingEvent;
import com.capg.smartcourier.repository.TrackingRepository;

@Service
public class MessageConsumer {

    @Autowired
    private TrackingRepository repo;

    @RabbitListener(queues = "tracking.queue")
    public void receiveMessage(TrackingEvent event) {

        Tracking tracking = new Tracking();
        tracking.setTrackingNumber(event.getTrackingNumber());
        tracking.setStatus(event.getStatus());
        tracking.setLocation(event.getLocation());
        tracking.setMessage(event.getMessage());

        repo.save(tracking);

        System.out.println("Tracking created from RabbitMQ: " + event.getTrackingNumber());
    }
}