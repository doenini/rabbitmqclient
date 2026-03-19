package com.example.rabbitmqclient;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class LiveMessageService {

	private static final long SSE_TIMEOUT = 0L;
	private static final int MAX_RECENT_MESSAGES = 50;

	private final CopyOnWriteArrayList<SseEmitter> emitters = new CopyOnWriteArrayList<>();
	private final List<LiveMessage> recentMessages = new ArrayList<>();
	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	public SseEmitter subscribe() {
		SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);
		emitters.add(emitter);
		emitter.onCompletion(() -> emitters.remove(emitter));
		emitter.onTimeout(() -> emitters.remove(emitter));
		emitter.onError(error -> emitters.remove(emitter));
		return emitter;
	}

	public synchronized List<LiveMessage> getRecentMessages() {
		return List.copyOf(recentMessages);
	}

	public void publish(String body) {
		LiveMessage message = new LiveMessage(body, OffsetDateTime.now().format(formatter));
		store(message);
		broadcast(message);
	}

	private synchronized void store(LiveMessage message) {
		recentMessages.add(message);
		if (recentMessages.size() > MAX_RECENT_MESSAGES) {
			recentMessages.remove(0);
		}
	}

	private void broadcast(LiveMessage message) {
		List<SseEmitter> staleEmitters = new ArrayList<>();
		for (SseEmitter emitter : emitters) {
			try {
				emitter.send(SseEmitter.event().name("message").data(message));
			} catch (IOException ex) {
				staleEmitters.add(emitter);
			}
		}
		emitters.removeAll(staleEmitters);
	}
}