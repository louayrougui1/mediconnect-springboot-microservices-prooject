
package com.mediconnect.appointment_service.messaging;

import com.mediconnect.appointment_service.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import org.springframework.stereotype.Component;

@Component
public class AppointmentPublisher {

    public void publish(AppointmentEvent event, String routingKey) {

        try (
                Connection connection = RabbitMQConfig.createConnection();
                Channel channel = connection.createChannel()
        ) {

            channel.basicPublish(
                    RabbitMQConfig.EXCHANGE,
                    routingKey,
                    null,
                    event.toJson().getBytes("UTF-8")
            );

            System.out.println("Message sent: " + event.toJson());

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to publish appointment event", e);
        }
    }
}
