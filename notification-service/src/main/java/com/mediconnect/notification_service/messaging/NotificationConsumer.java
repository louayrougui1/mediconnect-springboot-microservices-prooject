package com.mediconnect.notification_service.messaging;

import com.mediconnect.notification_service.config.RabbitMQConfig;
import com.mediconnect.notification_service.service.NotificationService;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.DeliverCallback;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Component
public class NotificationConsumer {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;


    private Connection connection;
    private Channel channel;

    public NotificationConsumer(
            NotificationService notificationService,
            ObjectMapper objectMapper
    ) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }
    @PostConstruct
    public void initialize() throws Exception {
        connection = RabbitMQConfig.createConnection();
        channel = connection.createChannel();

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String message = new String(
                    delivery.getBody(),
                    StandardCharsets.UTF_8
            );

            System.out.println("Received appointment event:");
            System.out.println(message);

            try {
                var event = objectMapper.readTree(message);

                Long userId = event.get("patientId").asLong();
                Long appointmentId = event.get("appointmentId").asLong();
                String eventType = event.get("eventType").asText();

                String notificationMessage =
                        eventType.equals("CREATED")
                                ? "Your appointment has been booked."
                                : "Your appointment has been cancelled.";

                notificationService.saveNotification(
                        userId,
                        appointmentId,
                        notificationMessage
                );

                System.out.println("Notification saved!");
            } catch (Exception e) {
                e.printStackTrace();
            }        };

        channel.basicConsume(
                RabbitMQConfig.QUEUE,
                true,
                deliverCallback,
                consumerTag -> {}
        );

        System.out.println("Notification Consumer is listening!");
    }

    @PreDestroy
    public void shutdown() throws Exception {
        if (channel != null && channel.isOpen()) channel.close();
        if (connection != null && connection.isOpen()) connection.close();
    }
}