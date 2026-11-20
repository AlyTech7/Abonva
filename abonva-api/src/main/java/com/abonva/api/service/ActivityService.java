package com.abonva.api.service;

import com.abonva.api.domain.ActivityEvent;
import com.abonva.api.domain.UserAccount;
import com.abonva.api.repository.ActivityEventRepository;
import com.abonva.api.repository.UserAccountRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActivityService {

	private final ActivityEventRepository events;
	private final UserAccountRepository users;

	public ActivityService(ActivityEventRepository events, UserAccountRepository users) {
		this.events = events;
		this.users = users;
	}

	@Transactional
	public void log(Long userId, String type, String message) {
		UserAccount user = users.findById(userId).orElseThrow();
		ActivityEvent event = new ActivityEvent();
		event.setUser(user);
		event.setType(type);
		event.setMessage(message.length() > 500 ? message.substring(0, 500) : message);
		events.save(event);
	}

	public List<Map<String, Object>> recent(Long userId) {
		return events.findTop20ByUserIdOrderByCreatedAtDesc(userId).stream()
				.map(e -> Map.<String, Object>of(
						"id", e.getId(),
						"type", e.getType(),
						"message", e.getMessage(),
						"createdAt", e.getCreatedAt() != null ? e.getCreatedAt() : Instant.now()))
				.toList();
	}
}
