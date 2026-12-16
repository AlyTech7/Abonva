package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class CatalogServiceTest {

	@Autowired CatalogService catalogService;
	@Autowired CancelGuideService cancelGuideService;

	@Test
	void catalogJsonLoadedAfterContextStart() {
		assertFalse(catalogService.templates().isEmpty(), "subscription-templates.json");
		assertFalse(cancelGuideService.all().isEmpty(), "cancel-guides.json");
	}
}