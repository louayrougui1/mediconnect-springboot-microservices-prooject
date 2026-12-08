
package com.mediconnect.appointment_service.messaging;

import com.mediconnect.appointment_service.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQInitializer implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {

        Connection connection = RabbitMQConfig.createConnection();
        Channel channel = connection.createChannel();

        try {
            RabbitMQConfig.declareTopology(channel);
        } finally {
            channel.close();
            connection.close();
        }
    }
}
