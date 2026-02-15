package com.example.notification_service.service;


import com.example.notification_service.entity.NotificationLog;
import com.example.notification_service.repository.NotificationRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    @Autowired
    private NotificationRepository repository;

    @RabbitListener(queues = "triage_queue")
    public void consumeMessage(String message) {
        // Check if this is a high-priority ER alert
        if (message.contains("PRIORITY 1")) {
            System.out.println("🚨🚨🚨 CODE BLUE ALERT 🚨🚨🚨");
            System.out.println("CRITICAL PATIENT ADMITTED: " + message.toUpperCase());
            System.out.println("RESOURCES DEPLOYED IMMEDIATELY.");
            System.out.println("🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨");
        } else {
            System.out.println("📋 Routine Admission: " + message);
        }

        // Save to the Notification Log Database
        NotificationLog log = new NotificationLog(message);
        repository.save(log);
    }
}