package com.example.rabbitmqclient;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Controller
public class WebController {

	private final LiveMessageService liveMessageService;
	private final RabbitProperties rabbitProperties;

	public WebController(LiveMessageService liveMessageService, RabbitProperties rabbitProperties) {
		this.liveMessageService = liveMessageService;
		this.rabbitProperties = rabbitProperties;
	}

	@GetMapping("/")
	public String index(Model model) {
		model.addAttribute("messages", liveMessageService.getRecentMessages());
		model.addAttribute("exchange", rabbitProperties.exchange());
		model.addAttribute("routingKey", rabbitProperties.routingKey());
		model.addAttribute("queue", rabbitProperties.queue());
		return "index";
	}

	@GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	@ResponseBody
	public SseEmitter stream() {
		return liveMessageService.subscribe();
	}
}