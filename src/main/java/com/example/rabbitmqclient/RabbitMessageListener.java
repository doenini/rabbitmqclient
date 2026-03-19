package com.example.rabbitmqclient;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMessageListener {

	private final LiveMessageService liveMessageService;

	public RabbitMessageListener(LiveMessageService liveMessageService) {
		this.liveMessageService = liveMessageService;
	}

	@RabbitListener(queues = "${app.rabbit.queue}")
	public void receiveMessage(String body) {
		liveMessageService.publish(body);
	}
}