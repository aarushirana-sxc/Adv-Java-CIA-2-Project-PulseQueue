package com.example.triage_service.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // 1. Define the Queue Name
    public static final String QUEUE_NAME = "triage_queue";
    public static final String EXCHANGE_NAME = "triage_exchange";
    public static final String ROUTING_KEY = "triage_routing_key";

    // 2. Create the Queue
    @Bean
    public Queue queue() {
        return new Queue(QUEUE_NAME);
    }

    // 3. Create the Exchange (The Post Office)
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    // 4. Bind them together
    @Bean
    public Binding binding(Queue queue, TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY);
    }
}