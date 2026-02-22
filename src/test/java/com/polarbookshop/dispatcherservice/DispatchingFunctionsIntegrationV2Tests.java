package com.polarbookshop.dispatcherservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.function.context.test.FunctionalSpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@FunctionalSpringBootTest
@Testcontainers
public class DispatchingFunctionsIntegrationV2Tests {
    private final Logger logger = LoggerFactory.getLogger(DispatchingFunctionsIntegrationV2Tests.class);

    private static final String INPUT_EXCHANGE = "order-accepted";
    private static final String OUTPUT_EXCHANGE = "order-dispatched";
    private static final String OUTPUT_QUEUE = "order-dispatched.dispatcher-service";
    private static final int RECEIVE_TIMEOUT_MS = 5000;

    @Container
    static RabbitMQContainer rabbitMQContainer = new RabbitMQContainer("rabbitmq:3.8-management-alpine")
            .withExposedPorts(5672, 15672)
            .withEnv("RABBITMQ_DEFAULT_USER", "guest")
            .withEnv("RABBITMQ_DEFAULT_PASS", "guest");

    @DynamicPropertySource
    static void rabbitProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.rabbitmq.host", rabbitMQContainer::getHost);
        registry.add("spring.rabbitmq.port", () -> rabbitMQContainer.getMappedPort(5672));
        registry.add("spring.rabbitmq.username", rabbitMQContainer::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbitMQContainer::getAdminPassword);
        // Log the RabbitMQ UI URL for debugging purposes
        System.out.println("RabbitMQ UI: http://localhost:" + rabbitMQContainer.getMappedPort(15672));
    }

    @Autowired
    AmqpAdmin amqpAdmin;

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    void declareOutputQueue() {
        TopicExchange exchange = new TopicExchange(OUTPUT_EXCHANGE, true, false);
        Queue queue = new Queue(OUTPUT_QUEUE, true, false, false);
        Binding binding = BindingBuilder.bind(queue).to(exchange).with("#");
        amqpAdmin.declareExchange(exchange);
        amqpAdmin.declareQueue(queue);
        amqpAdmin.declareBinding(binding);
    }

    @Test
    public void test() throws Exception {
        Long orderId = 12345L;
        OrderAcceptedMessage input = new OrderAcceptedMessage(orderId);

        MessageProperties props = new MessageProperties();
        props.setHeader("contentType", "application/json");
        props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        props.setContentEncoding("UTF-8");
        Message message = new Message(objectMapper.writeValueAsBytes(input), props);

        rabbitTemplate.send(INPUT_EXCHANGE, "", message);
        Message received = receiveWithTimeout(OUTPUT_QUEUE, RECEIVE_TIMEOUT_MS);
        assertNotNull(received, "No message received from output exchange");
        OrderDispatchedMessage dispatchedOrder =
                (OrderDispatchedMessage) new ObjectInputStream(new ByteArrayInputStream(received.getBody())).readObject();
        assertNotNull(dispatchedOrder);
        assertEquals(orderId, dispatchedOrder.orderId());
    }

    private Message receiveWithTimeout(String queueName, int timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        Message message = null;
        while (message == null && System.currentTimeMillis() < deadline) {
            message = rabbitTemplate.receive(queueName, 1000);
            if (message == null) {
                logger.info("No message yet, retrying...");
            }
        }
        return message;
    }
}
