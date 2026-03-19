package com.example.rabbitmqclient;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
@EnableConfigurationProperties(RabbitProperties.class)
public class RabbitConfig {

	@Bean
	Queue myQueue(RabbitProperties properties) {
		return new Queue(properties.queue(), true);
	}

	@Bean
	DirectExchange myExchange(RabbitProperties properties) {
		return new DirectExchange(properties.exchange(), true, false);
	}

	@Bean
	Binding myBinding(Queue myQueue, DirectExchange myExchange, RabbitProperties properties) {
		return BindingBuilder.bind(myQueue).to(myExchange).with(properties.routingKey());
	}
}