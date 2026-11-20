package com.abonva.api.web;

import com.abonva.api.security.AbonvaUserPrincipal;
import com.abonva.api.service.ActivityService;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

	private final ActivityService activityService;

	public ActivityController(ActivityService activityService) {
		this.activityService = activityService;
	}

	@GetMapping
	public List<Map<String, Object>> recent(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		return activityService.recent(principal.getId());
	}
}
