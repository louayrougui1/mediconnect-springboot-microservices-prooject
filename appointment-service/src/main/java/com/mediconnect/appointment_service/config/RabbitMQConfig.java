
package com.mediconnect.appointment_service.config;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class RabbitMQConfig {

    public static final String EXCHANGE = "appointment.exchange";
    public static final String QUEUE = "notification.queue";

    public static final String CREATED_ROUTING_KEY = "appointment.created";
    public static final String CANCELLED_ROUTING_KEY = "appointment.cancelled";

    public static Connection createConnection() throws IOException, TimeoutException {
        ConnectionFactory factory = new ConnectionFactory();

        factory.setHost("localhost");
        factory.setPort(5672);
        factory.setUsername("mediconnect");
        factory.setPassword("mediconnect123");

        return factory.newConnection();
    }

    public static void declareTopology(Channel channel) throws IOException {

        // Declare exchange
        channel.exchangeDeclare(EXCHANGE, "direct", true);

        // Declare queue
        channel.queueDeclare(QUEUE, true, false, false, null);

        // Declare bindings
        channel.queueBind(QUEUE, EXCHANGE, CREATED_ROUTING_KEY);
        channel.queueBind(QUEUE, EXCHANGE, CANCELLED_ROUTING_KEY);

        System.out.println("RabbitMQ topology declared successfully!");
    }
}
