
package com.mediconnect.notification_service.config;

import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class RabbitMQConfig {

    public static final String QUEUE = "notification.queue";

    public static Connection createConnection()
            throws IOException, TimeoutException {

        ConnectionFactory factory = new ConnectionFactory();

        factory.setHost("localhost");
        factory.setPort(5672);
        factory.setUsername("mediconnect");
        factory.setPassword("mediconnect123");

        return factory.newConnection();
    }
}
