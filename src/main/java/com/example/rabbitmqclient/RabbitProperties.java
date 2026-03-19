package com.example.rabbitmqclient;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rabbit")
public record RabbitProperties(String exchange, String routingKey, String queue) {
}